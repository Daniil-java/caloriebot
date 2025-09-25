package com.kuklin.caloriebot.telegram.handlers;

import com.kuklin.caloriebot.entities.Dish;
import com.kuklin.caloriebot.entities.TelegramUser;
import com.kuklin.caloriebot.services.DishService;
import com.kuklin.caloriebot.services.TelegramService;
import com.kuklin.caloriebot.telegram.utils.Command;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.meta.api.objects.Update;

import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
public class TodayUpdateHandler implements UpdateHandler{
    private final TelegramService telegramService;
    private final DishService dishService;
    @Override
    public void handle(Update update, TelegramUser telegramUser) {
        List<Dish> dishes = dishService.getTodayDishes(telegramUser.getTelegramId());
        telegramService.sendReturnedMessage(
                update.getMessage().getChatId(),
                getTodayDishes(dishes)
        );
    }

    private String getTodayDishes(List<Dish> dishes) {
        StringBuilder sb = new StringBuilder();
        sb.append("📖 <b>Дневник питания (сегодня)</b>\n\n");

        int cal = 0, fats = 0, proteins = 0, carbHyd = 0;
        for (Dish dish : dishes) {
            sb.append("🍽 ").append(Dish.getInfo(dish)).append("\n");
            cal += dish.getCalories();
            fats += dish.getFats();
            proteins += dish.getProteins();
            carbHyd += dish.getCarbohydrates();
        }

        sb.append("\n")
                .append("⚡ <b>ИТОГО:</b>\n")
                .append("🔥 Ккал: <b>").append(cal).append("</b>\n")
                .append("🥩 Белки: <b>").append(proteins).append(" г</b>\n")
                .append("🥑 Жиры: <b>").append(fats).append(" г</b>\n")
                .append("🍞 Углеводы: <b>").append(carbHyd).append(" г</b>");

        return sb.toString();

    }

    @Override
    public String getHandlerListName() {
        return Command.TODAY_LIST.getCommandText();
    }
}
