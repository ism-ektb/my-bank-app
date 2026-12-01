package ru.ism.accountapp.service.impl;

import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import ru.ism.accountapp.domain.User;
import ru.ism.accountapp.dto.ApiDtos.UserCreateRequest;
import ru.ism.accountapp.dto.ApiDtos.UserResponse;
import ru.ism.accountapp.dto.ApiDtos.UserUpdateRequest;
import ru.ism.accountapp.dto.ApiDtos.UserAuthResponse;
import ru.ism.accountapp.repository.UserRepository;
import ru.ism.accountapp.service.UserService;

import java.time.LocalDateTime;

/**
 * Сервис бизнес-логики управления пользователями.
 * Создаёт и обновляет пользователей, формирует DTO для клиентских и auth-сервисов.
 *
 * @since 1.0
 */
@Service
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;

    /**
     * Создаёт сервис пользователей.
     *
     * @param userRepository реактивный репозиторий пользователей
     */
    public UserServiceImpl(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    /** @param request данные нового пользователя */
    public Mono<UserResponse> create(UserCreateRequest request) {
        return userRepository.findByLogin(request.login())
                .flatMap(existing -> Mono.<User>error(
                        new ResponseStatusException(HttpStatus.CONFLICT, "User with this email already exists")
                ))
                .switchIfEmpty(
                        userRepository.save(new User(
                                null,
                                request.name(),
                                request.login(),
                                request.birthDate(),
                                request.password(),
                                LocalDateTime.now(),
                                LocalDateTime.now()
                        )))
                                .map(UserResponse::from);
    }

    /**
     * Обновляет данные пользователя.
     *
     * @param login логин пользователя
     * @param request поля для обновления
     * @return обновлённые данные пользователя
     */
    public Mono<UserResponse> update(String login, UserUpdateRequest request) {
        return userRepository.findByLogin(login)
                .switchIfEmpty(Mono.error(new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found")))
                .flatMap(existing -> userRepository.save(new User(
                        existing.id(),
                        request.name() != null ? request.name() : existing.name(),
                        existing.login(),
                        request.birthDate() != null ? request.birthDate() : existing.birthDate(),
                        request.password() == null || request.password().isEmpty() ? existing.password() : new BCryptPasswordEncoder().encode(request.password()),
                        existing.createdAt(),
                        LocalDateTime.now()
                )).map(UserResponse::from));
    }

    /** @param login логин исключаемого пользователя
     * @return поток остальных пользователей */
    public Flux<UserResponse> getUsersByLogin(String login) {
        return userRepository.findAll()
                .filter(user -> !login.equals(user.login()))
                .map(UserResponse::from);
    }

    /** @param login логин пользователя
     * @return данные профиля пользователя */
    public Mono<UserResponse> getByLogin(String login) {
        return userRepository.findByLogin(login)
                .switchIfEmpty(Mono.error(new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found")))
                .map(UserResponse::from);
    }

    /** @param login логин пользователя
     * @return данные пользователя для сервера аутентификации */
    public Mono<UserAuthResponse> getByLoginForAuth(String login) {
        return userRepository.findByLogin(login)
                .switchIfEmpty(Mono.error(new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found")))
                .map(UserAuthResponse::from);
    }

}
