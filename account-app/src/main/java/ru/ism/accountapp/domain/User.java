package ru.ism.accountapp.domain;

import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Пользователь банковского приложения.
 * Отображается на таблицу {@code app_users} через Spring Data R2DBC.
 *
 * @param id идентификатор пользователя
 * @param name имя пользователя
 * @param login уникальный логин
 * @param birthDate дата рождения
 * @param password хешированный пароль
 * @param createdAt дата и время создания
 * @param updatedAt дата и время обновления
 * @since 1.0
 */
@Table("app_users")
public record User(
        @Id Long id,
        @Column("username")
        String name,
        String login,
        @Column("birth_date")
        LocalDate birthDate,
        String password,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}