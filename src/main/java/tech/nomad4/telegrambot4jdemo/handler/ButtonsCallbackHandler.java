package tech.nomad4.telegrambot4jdemo.handler;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import tech.nomad4.telegrambot4j.api.TelegramApiClient;
import tech.nomad4.telegrambot4j.model.CallbackQuery;
import tech.nomad4.telegrambot4j.model.Update;
import tech.nomad4.telegrambot4j.service.UpdateHandler;

@Slf4j
@Component
@RequiredArgsConstructor
public class ButtonsCallbackHandler implements UpdateHandler {

    private final TelegramApiClient apiClient;

    @Override
    public boolean handle(Update update) {
        if (update.getCallbackQuery() == null) {
            return false;
        }

        CallbackQuery callback = update.getCallbackQuery();
        String data = callback.getData();
        Long chatId = callback.getMessage().getChat().getId();

        try {
            String response = switch (data) {
                case "approve" -> "✅ Approved!";
                case "reject"  -> "❌ Rejected!";
                case "info"    -> "ℹ️ This is a buttons demo using telegrambot4j.";
                default -> {
                    if (data.startsWith("counter_")) {
                        int count = Integer.parseInt(data.replace("counter_", ""));
                        yield "🔢 Counter: " + (count + 1);
                    }
                    yield "Unknown callback: " + data;
                }
            };

            apiClient.sendMessage(chatId, response);
            log.info("Callback handled: {}", data);
        } catch (Exception e) {
            log.error("Error handling callback: {}", e.getMessage());
        }

        return true;
    }
}