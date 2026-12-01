package ru.ism.accountapp.service;

import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import ru.ism.accountapp.dto.ApiDtos.UserAuthResponse;
import ru.ism.accountapp.dto.ApiDtos.UserCreateRequest;
import ru.ism.accountapp.dto.ApiDtos.UserResponse;
import ru.ism.accountapp.dto.ApiDtos.UserUpdateRequest;

/**
 * Определяет операции бизнес-логики для управления пользователями.
 */
public interface UserService {

    /**
     * Создаёт пользователя.
     *
     * @param request данные нового пользователя
     * @return реактивный результат с профилем созданного пользователя
     */
    Mono<UserResponse> create(UserCreateRequest request);

    /**
     * Обновляет данные пользователя.
     *
     * @param login логин пользователя
     * @param request поля для обновления
     * @return реактивный результат с обновлённым профилем
     */
    Mono<UserResponse> update(String login, UserUpdateRequest request);

    /**
     * Возвращает пользователей, кроме пользователя с указанным логином.
     *
     * @param login логин исключаемого пользователя
     * @return поток профилей остальных пользователей
     */
    Flux<UserResponse> getUsersByLogin(String login);

    /**
     * Находит профиль пользователя по логину.
     *
     * @param login логин пользователя
     * @return реактивный результат с профилем пользователя
     */
    Mono<UserResponse> getByLogin(String login);

    /**
     * Возвращает данные пользователя, необходимые серверу аутентификации.
     *
     * @param login логин пользователя
     * @return реактивный результат с данными пользователя для аутентификации
     */
    Mono<UserAuthResponse> getByLoginForAuth(String login);
}
