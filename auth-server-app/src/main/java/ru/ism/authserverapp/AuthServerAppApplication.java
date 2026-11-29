package ru.ism.authserverapp;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Основной класс сервера аутентификации и авторизации приложения.
 * Запускает Spring Boot-приложение и настраивает OAuth2/OpenID Connect,
 * аутентификацию пользователей и регистрацию новых аккаунтов.
 *
 * @author My Bank
 * @since 1.0
 */
@SpringBootApplication
public class AuthServerAppApplication {

    /**
     * Запускает сервер аутентификации.
     *
     * @param args аргументы командной строки
     */
    public static void main(String[] args) {
        SpringApplication.run(AuthServerAppApplication.class, args);
    }
}
