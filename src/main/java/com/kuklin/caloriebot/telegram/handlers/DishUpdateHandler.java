package com.kuklin.caloriebot.telegram.handlers;

import com.kuklin.caloriebot.entities.Dish;
import com.kuklin.caloriebot.entities.TelegramUser;
import com.kuklin.caloriebot.services.DishService;
import com.kuklin.caloriebot.services.OpenAiIntegrationService;
import com.kuklin.caloriebot.services.TelegramService;
import com.kuklin.caloriebot.telegram.utils.Command;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.meta.api.objects.Message;
import org.telegram.telegrambots.meta.api.objects.PhotoSize;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.InlineKeyboardMarkup;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.InlineKeyboardButton;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Base64;
import java.util.Collections;
import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
public class DishUpdateHandler implements UpdateHandler{
    private final TelegramService telegramService;
    private final DishService dishService;
    private final OpenAiIntegrationService openAiIntegrationService;
    private static final String VOICE_ERROR_MESSAGE =
            "Ошибка! Не получилось обработать голосовое сообщение";
    private static final String PHOTO_ERROR_MESSAGE =
            "Ошибка! Не получилось обработать фото";
    private static final String ERROR_MESSAGE =
            "Данное сообщение не поддержтвается";
    private static final String ERROR_CONTENT_MESSAGE =
            "Это не съедобно!";
    @Override
    public void handle(Update update, TelegramUser telegramUser) {

        Dish dish = getDishOrNull(update, telegramUser);
        if (dish == null) return;

        telegramService.sendReturnedMessage(
                update.getMessage().getChatId(),
                Dish.getInfo(dish),
                getInlineMessage(dish.getId()),
                null
        );

    }

    private Dish getDishOrNull(Update update, TelegramUser telegramUser) {
        Long userId = telegramUser.getTelegramId();
        Dish dish;
        if (update.hasMessage() && update.getMessage().hasPhoto()) {
            dish = processPhotoOrNull(userId, update.getMessage());
        } else if (update.hasMessage() && update.getMessage().hasVoice()) {
            String request = processVoiceMessageOrNull(update.getMessage());
            dish = processTextOrNull(userId, request, update.getMessage().getChatId());
        } else {
            dish = processTextOrNull(userId, update.getMessage().getText(), update.getMessage().getChatId());
        }

        if (dish == null) {
            telegramService.sendReturnedMessage(update.getMessage().getChatId(), ERROR_CONTENT_MESSAGE);
            return null;
        }
        return dish;
    }

    private Dish processTextOrNull(Long userId, String message, long chatId) {
        if (message == null) {
            telegramService.sendReturnedMessage(chatId, ERROR_MESSAGE);
            return null;
        }
        return dishService.getDishByDescriptionOrNull(userId, message);
    }

    private String processVoiceMessageOrNull(Message message) {
        Long chatId = message.getChatId();
        String request = convertVoiceToText(message);

        if (request == null) {
            telegramService.sendReturnedMessage(chatId, VOICE_ERROR_MESSAGE);
            return null;
        }

        log.info(request);
        return request;
    }

    private String convertVoiceToText(Message message) {
        log.info("Скачивание аудиофайла с телеграмма...");
        String fileId = message.getVoice().getFileId();
        byte[] inputAudioFile = telegramService.downloadFileOrNull(fileId);
        if (inputAudioFile == null) {
            log.info("Аудиофайла не существует.");
            return null;
        }
        return openAiIntegrationService.fetchAudioResponse(inputAudioFile);
    }

    private Dish processPhotoOrNull(Long userId, Message message) {
        List<PhotoSize> photos = message.getPhoto();
        // Берём самое большое (последний элемент списка)
        PhotoSize photo = photos.get(photos.size() - 1);

        InputStream file = new ByteArrayInputStream(
                telegramService.downloadFileOrNull(photo.getFileId()));
        try {
            return dishService.getDishDtoByPhotoOrNull(userId, toBase64(file));
        } catch (IOException e) {
            log.error("ERROR");
            telegramService.sendReturnedMessage(message.getChatId(), PHOTO_ERROR_MESSAGE);
            return null;
        }
    }

    private static String toBase64(InputStream inputStream) throws IOException {
        return "data:image/jpeg;base64," + Base64.getEncoder().encodeToString(inputStream.readAllBytes());
    }

    public static InlineKeyboardMarkup getInlineMessage(Long dishId) {
        String callbackData = Command.DELETE.getCommandText() + " " + dishId;
        String buttonText = "Удалить из дневника";

        InlineKeyboardButton button = new InlineKeyboardButton();
        button.setText(buttonText);
        button.setCallbackData(callbackData);

        InlineKeyboardMarkup markup = new InlineKeyboardMarkup();
        markup.setKeyboard(Collections.singletonList(Collections.singletonList(button)));

        return markup;
    }

    @Override
    public String getHandlerListName() {
        return Command.GENERAL.getCommandText();
    }
}
