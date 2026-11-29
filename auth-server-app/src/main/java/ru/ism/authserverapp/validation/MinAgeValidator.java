package ru.ism.authserverapp.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

import java.time.LocalDate;

/**
 * Валидатор ограничения {@link MinAge} для дат рождения.
 * Проверяет, что указанная дата рождения не позднее допустимой даты для требуемого возраста.
 *
 * @since 1.0
 */
public class MinAgeValidator implements ConstraintValidator<MinAge, LocalDate> {

    private int minAge;

    /**
     * Инициализирует валидатор минимальным возрастом из аннотации.
     *
     * @param constraintAnnotation аннотация ограничения
     */
    @Override
    public void initialize(MinAge constraintAnnotation) {
        this.minAge = constraintAnnotation.value();
    }

    /**
     * Проверяет, достиг ли пользователь требуемого возраста.
     *
     * @param birthDate дата рождения пользователя
     * @param context контекст валидации
     * @return {@code true}, если дата допустима или {@code null}
     */
    @Override
    public boolean isValid(LocalDate birthDate, ConstraintValidatorContext context) {
        if (birthDate == null) {
            return true; // null обрабатывает @NotNull отдельно
        }

        LocalDate today = LocalDate.now();
        LocalDate minAllowedDate = today.minusYears(minAge);

        return !birthDate.isAfter(minAllowedDate);
    }
}