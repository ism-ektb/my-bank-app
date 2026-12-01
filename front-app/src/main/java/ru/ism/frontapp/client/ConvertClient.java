package ru.ism.frontapp.client;

import jakarta.validation.constraints.NotNull;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;
import ru.ism.frontapp.domain.Currency;

import java.math.BigDecimal;

@Component
/**
 * Реактивный HTTP-клиент для конвертации валют через convert-сервис.
 */
public class ConvertClient {

    private final WebClient webClient;

    ConvertClient(WebClient userWebClient, @Value("${bank.convert_app}") String baseUrl) {
        this.webClient = userWebClient.mutate()
                .baseUrl(baseUrl)
                .build();
    }

    /**
     * Выполняет конвертацию между счетами текущего пользователя.
     *
     * @param request исходная и целевая валюты, а также сумма
     * @return реактивный результат операции
     */
    public Mono<Void> convertCurrency(FrontConvertRequest request) {
        return webClient.put()
                .uri("/api/convert")
                .bodyValue(request)
                .retrieve()
                .onStatus(HttpStatusCode::isError, response ->
                        response.bodyToMono(String.class)
                                .defaultIfEmpty("Ошибка конвертации")
                                .flatMap(message -> Mono.error(new IllegalStateException(message))))
                .bodyToMono(Void.class);
    }

    /** Содержит параметры запроса на конвертацию валюты. */
    public record FrontConvertRequest(
            @NotNull Currency toCurrency,
            @NotNull Currency fromCurrency,
            @NotNull BigDecimal sum) {
    }
}
