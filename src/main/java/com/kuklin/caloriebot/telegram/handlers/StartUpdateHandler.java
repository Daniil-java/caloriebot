package com.kuklin.caloriebot.telegram.handlers;

import com.kuklin.caloriebot.entities.TelegramUser;
import com.kuklin.caloriebot.services.TelegramService;
import com.kuklin.caloriebot.telegram.utils.Command;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.meta.api.objects.Update;

@Component
@RequiredArgsConstructor
public class StartUpdateHandler implements UpdateHandler {

    private static final String START_MESSAGE =
            """
                    Отправь фото блюда, напиши его описание или отправь голосовое сообщение, чтобы получить КБЖУ блюда!
                    /today - получить дневник питания за сегодня
                    """;
    private final TelegramService telegramService;

    @Override
    public void handle(Update update, TelegramUser telegramUser) {
        telegramService.sendReturnedMessage(update.getMessage().getChatId(), START_MESSAGE);
    }

    @Override
    public String getHandlerListName() {
        return Command.START.getCommandText();
    }
}
