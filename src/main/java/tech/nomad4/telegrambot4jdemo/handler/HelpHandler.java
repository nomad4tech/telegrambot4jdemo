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
public class HelpHandler implements UpdateHandler {

    private final TelegramApiClient apiClient;

    @Override
    public boolean handle(Update update) {
        if (update.getMessage() == null || !"/help".equals(update.getMessage().getText())) {
            return false;
        }

        try {
            apiClient.sendMessage(
                    update.getMessage().getChat().getId(),
                    "ℹ️ *Help*\n\n" +
                            "/start - Start the bot\n" +
                            "/help - Show this help\n" +
                            "/scan - Scan trading positions\n" +
                            "/buttons - Inline buttons demo",
                    "Markdown", null, null
            );
        } catch (Exception e) {
            log.error("Error handling /help: {}", e.getMessage());
        }

        return true;
    }
}