package ru.ism.accountapp.dto;

import jakarta.validation.constraints.*;
import ru.ism.accountapp.domain.Account;
import ru.ism.accountapp.domain.Currency;
import ru.ism.accountapp.domain.User;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Контейнер DTO-запросов и DTO-ответов REST API модуля account-app.
 * Nested-record-типы используются для сериализации JSON и валидации входных данных.
 *
 * @since 1.0
 */
public class ApiDtos {

    public record UserCreateRequest(
            @NotBlank String name,
            @NotBlank String login,
            LocalDate birthDate,
            @NotBlank String password
    ) {
    }

    public record UserUpdateRequest(
            String name,
            LocalDate birthDate,
            String password
    ) {
    }

    public record UserResponse(
            Long id,
            String name,
            String login,
            LocalDate birthDate,
            LocalDateTime createdAt,
            LocalDateTime updatedAt
    ) {
        /** Преобразует доменную сущность пользователя в DTO ответа. */
        public static UserResponse from(User user) {
            return new UserResponse(
                    user.id(),
                    user.name(),
                    user.login(),
                    user.birthDate(),
                    user.createdAt(),
                    user.updatedAt()
            );
        }
    }

    public record AccountCreateRequest(
            @NotNull Currency currency,
            @NotNull @DecimalMin(value = "0.00", inclusive = true) BigDecimal initialBalance
    ) {
    }

    public record AccountResponse(
            Long id,
            String userLogin,
            String number,
            BigDecimal balance,
            String currency,
            LocalDateTime createdAt,
            LocalDateTime updatedAt
    ) {
        /** Преобразует доменную сущность счёта в DTO ответа. */
        public static AccountResponse from(Account account) {
            return new AccountResponse(
                    account.id(),
                    account.userLogin(),
                    account.number(),
                    account.balance(),
                    account.currency(),
                    account.createdAt(),
                    account.updatedAt()
            );
        }
    }

    public record BalanceChangeRequest(
            @NotNull BigDecimal delta,
            @NotNull Currency currency
    ) {
    }

    public record UserAuthResponse(
            Long id,
            String name,
            String login,
            LocalDate birthDate,
            String password) {
        /** Преобразует пользователя в данные для сервиса аутентификации. */
        public static UserAuthResponse from(User user) {
            return new UserAuthResponse(
                    user.id(),
                    user.name(),
                    user.login(),
                    user.birthDate(),
                    user.password()
            );
        }
    }

    public record ConvertRequest(
            @NotNull Currency toCurrency,
            @NotNull Currency fromCurrency,
            @NotNull BigDecimal toSum,
            @NotNull BigDecimal fromSum
    ) {

    }

    public record TransferRequest(
            @NotNull String toLogin,
            @NotNull Currency currency,
            @NotNull @Positive BigDecimal sum
    ){}
}
