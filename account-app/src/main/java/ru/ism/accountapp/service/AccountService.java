package ru.ism.accountapp.service;

import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import ru.ism.accountapp.domain.Currency;
import ru.ism.accountapp.dto.ApiDtos.AccountCreateRequest;
import ru.ism.accountapp.dto.ApiDtos.AccountResponse;

import java.math.BigDecimal;

/**
 * Определяет операции бизнес-логики для управления банковскими счетами.
 */
public interface AccountService {

    /**
     * Создаёт счёт указанной валюты для пользователя.
     *
     * @param userLogin логин владельца счёта
     * @param request параметры создаваемого счёта
     * @return реактивный результат с созданным счётом
     */
    Mono<AccountResponse> createForUser(String userLogin, AccountCreateRequest request);

    /**
     * Удаляет счёт пользователя, если его баланс равен нулю.
     *
     * @param userLogin логин владельца счёта
     * @param currency валюта удаляемого счёта
     * @return реактивный результат удаления
     */
    Mono<Void> deleteForUser(String userLogin, Currency currency);

    /**
     * Возвращает счета пользователя.
     *
     * @param userLogin логин владельца счетов
     * @return поток счетов пользователя
     */
    Flux<AccountResponse> findByUserLogin(String userLogin);

    /**
     * Находит счёт по идентификатору.
     *
     * @param accountId идентификатор счёта
     * @return реактивный результат с найденным счётом
     */
    Mono<AccountResponse> getById(Long accountId);

    /**
     * Пополняет счёт пользователя.
     *
     * @param login логин владельца счёта
     * @param currency валюта счёта
     * @param sum сумма пополнения
     * @return реактивный результат операции
     */
    Mono<Void> addBalance(String login, Currency currency, BigDecimal sum);

    /**
     * Списывает средства со счёта пользователя.
     *
     * @param login логин владельца счёта
     * @param currency валюта счёта
     * @param sum сумма списания
     * @return реактивный результат операции
     */
    Mono<Void> reduceBalance(String login, Currency currency, BigDecimal sum);

    /**
     * Переводит средства между счетами пользователей в одной валюте.
     *
     * @param fromLogin логин отправителя
     * @param toLogin логин получателя
     * @param currency валюта перевода
     * @param sum сумма перевода
     * @return реактивный результат операции
     */
    Mono<Void> transferBalance(String fromLogin, String toLogin, Currency currency, BigDecimal sum);

    /**
     * Конвертирует средства между счетами пользователя в разных валютах.
     *
     * @param toCurrency валюта счёта-получателя
     * @param toSum сумма зачисления
     * @param fromSum сумма списания
     * @param fromCurrency валюта счёта-источника
     * @param login логин владельца счетов
     * @return реактивный результат операции
     */
    Mono<Void> convertBalance(
            Currency toCurrency,
            BigDecimal toSum,
            BigDecimal fromSum,
            Currency fromCurrency,
            String login
    );
}
