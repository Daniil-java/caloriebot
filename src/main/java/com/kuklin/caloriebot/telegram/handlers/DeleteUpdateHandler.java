package com.kuklin.caloriebot.telegram.handlers;

import com.kuklin.caloriebot.entities.TelegramUser;
import com.kuklin.caloriebot.services.DishService;
import com.kuklin.caloriebot.services.TelegramService;
import com.kuklin.caloriebot.telegram.utils.Command;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.meta.api.objects.CallbackQuery;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.InlineKeyboardMarkup;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.InlineKeyboardButton;

import java.util.Collections;

@RequiredArgsConstructor
@Component
public class DeleteUpdateHandler implements UpdateHandler{
    private final TelegramService telegramService;
    private final DishService dishService;
    private static final String ERROR_MSG = "";
    @Override
    public void handle(Update update, TelegramUser telegramUser) {
        CallbackQuery callback = update.getCallbackQuery();
        Long chatId = callback.getMessage().getChatId();
        Integer messageId = callback.getMessage().getMessageId();

        String[] data = callback.getData().split(" ");
        String dishId = data[1];

        dishService.removeByDishId(Long.valueOf(dishId));
        telegramService.editMarkup(chatId, messageId, getInlineMessage());
    }

    public static InlineKeyboardMarkup getInlineMessage() {
        String callbackData = "temp";
        String buttonText = "НЕ УЧИТЫВАЕТСЯ";

        InlineKeyboardButton button = new InlineKeyboardButton();
        button.setText(buttonText);
        button.setCallbackData(callbackData);

        InlineKeyboardMarkup markup = new InlineKeyboardMarkup();
        markup.setKeyboard(Collections.singletonList(Collections.singletonList(button)));

        return markup;
    }

    @Override
    public String getHandlerListName() {
        return Command.DELETE.getCommandText();
    }
}
