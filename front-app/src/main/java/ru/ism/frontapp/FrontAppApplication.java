package ru.ism.frontapp;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
/** Точка входа в веб-приложение банковского интерфейса. */
public class FrontAppApplication {

    /**
     * Запускает приложение Spring Boot.
     *
     * @param args аргументы командной строки
     */
    public static void main(String[] args) {
        SpringApplication.run(FrontAppApplication.class, args);
    }

}
