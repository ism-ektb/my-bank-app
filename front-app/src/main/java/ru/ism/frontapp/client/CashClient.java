package ru.ism.frontapp.client;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatusCode;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;
import ru.ism.frontapp.domain.Currency;

import java.math.BigDecimal;

@Component
/**
 * Реактивный HTTP-клиент для пополнения и списания средств через cash-сервис.
 */
public class CashClient {

    private final WebClient webClient;

    CashClient(WebClient webClient,  @Value("${bank.cash_app}") String baseUrl) {
        this.webClient = webClient.mutate()
                .baseUrl(baseUrl).build();
    }

    /**
     * Пополняет счёт текущего пользователя.
     *
     * @param currency валюта счёта
     * @param delta положительная сумма пополнения
     * @return реактивный результат операции
     */
    public Mono<Void> addBalance(Currency currency, BigDecimal delta) {
        return changeBalance("/api/add", currency, delta, "Ошибка пополнения счета");
    }

    /**
     * Списывает средства со счёта текущего пользователя.
     *
     * @param currency валюта счёта
     * @param delta положительная сумма списания
     * @return реактивный результат операции
     */
    public Mono<Void> reduceBalance(Currency currency, BigDecimal delta) {
        return changeBalance("/api/reduce", currency, delta, "Ошибка снятия средств");
    }

    private Mono<Void> changeBalance(String path, Currency currency, BigDecimal delta, String errorMessage) {
        return webClient.put()
                .uri(path)
                .bodyValue(new BalanceChangeRequest(delta, currency))
                .retrieve()
                .onStatus(HttpStatusCode::isError, response ->
                        response.bodyToMono(String.class)
                                .defaultIfEmpty(errorMessage)
                                .flatMap(message -> Mono.error(new IllegalStateException(message))))
                .bodyToMono(Void.class);
    }

    /** Передаёт параметры изменения баланса cash-сервису. */
    public record BalanceChangeRequest(BigDecimal delta, Currency currency) {
    }
}
