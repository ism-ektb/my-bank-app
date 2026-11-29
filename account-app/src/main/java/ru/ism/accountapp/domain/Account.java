package ru.ism.accountapp.domain;

import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Банковский счёт пользователя.
 * Отображается на таблицу {@code user_accounts} через Spring Data R2DBC.
 *
 * @param id идентификатор счёта
 * @param userLogin логин владельца
 * @param number номер счёта
 * @param balance текущий баланс
 * @param currency код валюты
 * @param createdAt дата и время создания
 * @param updatedAt дата и время последнего изменения
 * @since 1.0
 */
@Table("user_accounts")
public record Account(
        @Id Long id,
        @Column("user_login")
        String userLogin,
        String number,
        BigDecimal balance,
        String currency,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}
