package ru.ism.accountapp.controller;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import ru.ism.accountapp.dto.ApiDtos.UserCreateRequest;
import ru.ism.accountapp.dto.ApiDtos.UserResponse;
import ru.ism.accountapp.dto.ApiDtos.UserUpdateRequest;
import ru.ism.accountapp.dto.ApiDtos.UserAuthResponse;
import ru.ism.accountapp.service.UserService;

/**
 * REST-контроллер управления профилями пользователей.
 * Предоставляет endpoints регистрации, получения, обновления и аутентификации пользователей.
 *
 * @since 1.0
 */
@RestController
@RequestMapping("/api")
public class UserController {

    /** @param userService сервис управления пользователями */
    public UserController(UserService userService) {
        this.userService = userService;
    }

    private final UserService userService;

    /** Создаёт пользователя. @param request данные пользователя @return созданный профиль */
    @PostMapping("/users")
    @PreAuthorize("hasRole('SERVER')")
    public Mono<ResponseEntity<UserResponse>> createUser(@Valid @RequestBody UserCreateRequest request) {
        return userService.create(request)
                .map(user -> ResponseEntity.status(HttpStatus.CREATED).body(user));
    }

    /** Получает всех пользователей, кроме текущего. */
    @GetMapping("/users/names/others")
    @PreAuthorize("hasRole('USER')")
    public Flux<UserResponse> getNamesOfOtherUsers(Authentication authentication) {
        return userService.getUsersByLogin(authentication.getName());
    }

    /** Получает профиль текущего пользователя. */
    @GetMapping("/users/login")
    @PreAuthorize("hasRole('USER')")
    public Mono<ResponseEntity<UserResponse>> getUserByLogin(Authentication authentication) {
        return userService.getByLogin(authentication.getName())
                .map(ResponseEntity::ok);
    }

    /** Обновляет профиль текущего пользователя. */
    @PutMapping("/users")
    @PreAuthorize("hasRole('USER') && hasAuthority('account_write')")
    public Mono<ResponseEntity<UserResponse>> updateUser(
            Authentication authentication,
            @Valid @RequestBody UserUpdateRequest request
    ) {
        return userService.update(authentication.getName(), request)
                .map(ResponseEntity::ok);
    }

    /** Возвращает данные пользователя для сервера аутентификации. */
    @GetMapping("/users/login/{login}/auth")
    @PreAuthorize("hasRole('SERVER')")
    public Mono<ResponseEntity<UserAuthResponse>> getUserByLoginForAuth(@PathVariable String login) {

        return userService.getByLoginForAuth(login)
                .switchIfEmpty(Mono.error(new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found")))
                .map(user -> ResponseEntity.ok(new UserAuthResponse(
                        user.id(),
                        user.name(),
                        user.login(),
                        user.birthDate(),
                        user.password()
                )));
    }
}