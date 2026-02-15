package tech.nomad4.telegrambot4jdemo.handler;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import tech.nomad4.telegrambot4j.api.TelegramApiClient;
import tech.nomad4.telegrambot4j.model.Update;
import tech.nomad4.telegrambot4j.service.UpdateHandler;

@Slf4j
@Component
@RequiredArgsConstructor
public class StartCommandHandler implements UpdateHandler {

    private final TelegramApiClient apiClient;

    @Override
    public boolean handle(Update update) {
        if (update.getMessage() == null || !"/start".equals(update.getMessage().getText())) {
            return false;
        }

        try {
            apiClient.sendMessage(
                    update.getMessage().getChat().getId(),
                    "🚀 *Bot started!*\n\n" +
                            "Available commands:\n" +
                            "/start - Start\n" +
                            "/help - Help\n" +
                            "/scan - Scan positions\n" +
                            "/buttons - Buttons demo",
                    "Markdown", null, null
            );
        } catch (Exception e) {
            log.error("Error handling /start: {}", e.getMessage());
        }

        return true;
    }
}