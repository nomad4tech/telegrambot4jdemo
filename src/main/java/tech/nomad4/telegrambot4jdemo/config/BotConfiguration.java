package tech.nomad4.telegrambot4jdemo.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import tech.nomad4.telegrambot4j.api.TelegramApiClient;
import tech.nomad4.telegrambot4j.service.TelegramBotPollingService;
import tech.nomad4.telegrambot4j.service.UpdateDispatcher;
import tech.nomad4.telegrambot4j.service.UpdateHandler;

import java.util.List;

@Slf4j
@Configuration
public class BotConfiguration {

    // Option 1: default config (connection pooling, retry, timeouts out of the box)
    @Bean
    @ConditionalOnProperty(name = "telegram.bot.token")
    public TelegramApiClient telegramApiClient(@Value("${telegram.bot.token}") String token) {
        return new TelegramApiClient(token);
    }

    // Option 2: custom OkHttpClient - uncomment to use (proxy, interceptors, custom SSL, etc.)
    /*
    @Bean
    @ConditionalOnProperty(name = "telegram.bot.token")
    public TelegramApiClient telegramApiClient(@Value("${telegram.bot.token}") String token) {
        OkHttpClient customClient = new OkHttpClient.Builder()
            .proxy(new Proxy(Proxy.Type.HTTP, new InetSocketAddress("proxy.host", 8080)))
            .connectTimeout(15, TimeUnit.SECONDS)
            .build();
        return new TelegramApiClient(token, customClient);
    }
    */

    // Option 3: custom TelegramApiConfig - uncomment to use
    /*
    @Bean
    @ConditionalOnProperty(name = "telegram.bot.token")
    public TelegramApiClient telegramApiClient(@Value("${telegram.bot.token}") String token) {
        TelegramApiConfig config = TelegramApiConfig.builder()
            .maxIdleConnections(10)
            .connectTimeout(Duration.ofSeconds(15))
            .readTimeout(Duration.ofSeconds(60))
            .maxRetryAttempts(5)
            .build();
        return new TelegramApiClient(token, config);
    }
    */

    @Bean
    @ConditionalOnProperty(name = "telegram.bot.token")
    public UpdateDispatcher updateDispatcher(List<UpdateHandler> handlers) {
        log.info("Registering {} handler(s):", handlers.size());
        handlers.forEach(h -> log.info("  - {}", h.getClass().getSimpleName()));
        return new UpdateDispatcher(handlers);
    }

    @Bean
    @ConditionalOnProperty(name = "telegram.bot.token")
    public TelegramBotPollingService pollingService(
            TelegramApiClient apiClient,
            UpdateDispatcher dispatcher,
            @Value("${telegram.bot.polling.timeout:30}") int pollingTimeout,
            @Value("${telegram.bot.polling.error-delay:3000}") int errorDelay,
            @Value("${telegram.bot.name:bot}") String botName) {

        TelegramBotPollingService service = new TelegramBotPollingService(apiClient,
                dispatcher,
                true);
        service.setPollingTimeout(pollingTimeout);
        service.setErrorDelay(errorDelay);
        service.setBotName(botName);
        return service;
    }

    @Bean
    public ObjectMapper objectMapper() {
        return new ObjectMapper();
    }
}