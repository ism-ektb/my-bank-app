package ru.ism.frontapp.client;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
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
 * Реактивный HTTP-клиент для перевода средств между пользователями.
 */
public class TransferClient {
    private final WebClient webClient;

    TransferClient(WebClient webClient, @Value("${bank.transfer_app}") String baseUrl) {
        this.webClient = webClient.mutate()
                .baseUrl(baseUrl).build();
    }

    /**
     * Переводит средства на счёт другого пользователя.
     *
     * @param request получатель, валюта и сумма перевода
     * @return реактивный результат операции
     */
    public Mono<Void> transferBalance(TransferRequest request) {
        return webClient.put()
                .uri("api/transfer")
                .bodyValue(request)
                .retrieve()
                .onStatus(HttpStatusCode::isError, response ->
                        response.bodyToMono(String.class)
                                .defaultIfEmpty("Ошибка при переводе средств")
                                .flatMap(message -> Mono.error(new IllegalStateException(message))))
                .bodyToMono(Void.class);
    }

    /** Содержит параметры изменения баланса. */
    public record BalanceChangeRequest(BigDecimal delta, Currency currency) {
    }

    /** Содержит параметры перевода средств. */
    public record TransferRequest(
            @NotNull String toLogin,
            @NotNull Currency currency,
            @NotNull @Positive BigDecimal sum
    ) {
    }
}
