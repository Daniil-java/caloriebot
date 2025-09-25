package com.kuklin.caloriebot.telegram;

import com.kuklin.caloriebot.entities.TelegramUser;
import com.kuklin.caloriebot.services.TelegramUserService;
import com.kuklin.caloriebot.telegram.handlers.UpdateHandler;
import com.kuklin.caloriebot.telegram.utils.Command;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.api.objects.User;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
@Slf4j
public class TelegramFacade {
    @Autowired
    private TelegramUserService telegramUserService;
    private Map<String, UpdateHandler> updateHandlerMap = new ConcurrentHashMap<>();

    public void register(String command, UpdateHandler updateHandler) {
        if (updateHandlerMap.containsKey(command)) {
            log.error("This command is already exists!");
        }
        updateHandlerMap.put(command, updateHandler);
    }

    public void handleUpdate(Update update) {
        if (!update.hasCallbackQuery() && !update.hasMessage()) return;
        User user = update.getMessage() != null ?
                update.getMessage().getFrom() :
                update.getCallbackQuery().getFrom();

        TelegramUser telegramUser = telegramUserService.createOrGetUserByTelegram(user);

        UpdateHandler updateHandler = processInputUpdate(update);
        if (updateHandler == null) {
            log.error("Не удалось найти подходящий хендлер. Ответа не будет");
        } else {
            updateHandler.handle(update, telegramUser);
        }
    }

    public UpdateHandler processInputUpdate(Update update) {
        String request = null;

        if (update.hasCallbackQuery()) {
            request = update.getCallbackQuery().getData().split(" ")[0];
            if (request == null) {
                return null;
            } else {
                return updateHandlerMap.get(Command.DELETE.getCommandText());
            }
        } else if (update.hasMessage()) {
            var message = update.getMessage();

            if (message.hasPhoto()) {
                return updateHandlerMap.get(Command.GENERAL.getCommandText());
            }

            request = message.getText();
        }

        // если request пустой (и это не callback), возвращаем GENERAL
        if (request == null) {
            return updateHandlerMap.get(Command.GENERAL.getCommandText());
        }

        UpdateHandler updateHandler = updateHandlerMap.get(request);
        return updateHandler == null ? updateHandlerMap.get(Command.GENERAL.getCommandText()) : updateHandler;


    }
}
