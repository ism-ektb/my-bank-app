package ru.ism.accountapp;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Основной класс Spring Boot-приложения модуля управления аккаунтами.
 * Запускает REST API пользователей и банковских счетов.
 *
 * @since 1.0
 */
@SpringBootApplication
public class AccountAppApplication {

    /**
     * Запускает приложение account-app.
     *
     * @param args аргументы командной строки
     */
    public static void main(String[] args) {
        SpringApplication.run(AccountAppApplication.class, args);
    }

}
