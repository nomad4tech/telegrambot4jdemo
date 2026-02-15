package tech.nomad4.telegrambot4jdemo.handler;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import tech.nomad4.telegrambot4j.api.TelegramApiClient;
import tech.nomad4.telegrambot4j.model.Update;
import tech.nomad4.telegrambot4j.service.UpdateHandler;

import java.util.Map;

@Slf4j
@Component
@RequiredArgsConstructor
public class ButtonsCommandHandler implements UpdateHandler {

    private final TelegramApiClient apiClient;
    private final ObjectMapper objectMapper;

    private static final String KEYBOARD_JSON = """
        {
            "inline_keyboard": [
                [{"text": "✅ Approve", "callback_data": "approve"},
                 {"text": "❌ Reject", "callback_data": "reject"}],
                [{"text": "ℹ️ Info", "callback_data": "info"}],
                [{"text": "🔢 Counter: 0", "callback_data": "counter_0"}]
            ]
        }
        """;

    @Override
    public boolean handle(Update update) {
        if (update.getMessage() == null || !"/buttons".equals(update.getMessage().getText())) {
            return false;
        }

        try {
            @SuppressWarnings("unchecked")
            Map<String, Object> keyboard = objectMapper.readValue(KEYBOARD_JSON, Map.class);
            apiClient.sendMessage(
                    update.getMessage().getChat().getId(),
                    "🎛️ Choose an action:", null, null, keyboard
            );
        } catch (Exception e) {
            log.error("Error sending buttons: {}", e.getMessage());
        }

        return true;
    }
}