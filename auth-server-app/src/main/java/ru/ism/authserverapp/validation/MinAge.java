package ru.ism.authserverapp.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.*;

/**
 * Ограничение валидации для проверки минимального возраста пользователя.
 * Применяется к полям и параметрам типа {@link java.time.LocalDate}.
 *
 * @since 1.0
 */
@Documented
@Constraint(validatedBy = MinAgeValidator.class)
@Target({ ElementType.FIELD, ElementType.PARAMETER })
@Retention(RetentionPolicy.RUNTIME)
public @interface MinAge {

    /** @return текст сообщения об ошибке валидации */
    String message() default "Пользователю должно быть не меньше {value} лет";

    /** @return группы валидации, к которым относится ограничение */
    Class<?>[] groups() default {};

    /** @return полезная нагрузка ограничений */
    Class<? extends Payload>[] payload() default {};

    /** @return требуемый минимальный возраст в годах */
    int value();
}