package ru.ism.authserverapp.client;

import org.springframework.http.HttpStatusCode;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import ru.ism.authserverapp.web.RegisterForm;

import java.time.LocalDate;

/**
 * Клиент REST-сервиса аккаунтов.
 * Получает данные пользователя для входа и отправляет запросы на регистрацию,
 * а также преобразует ответы сервиса в доменные объекты Spring Security.
 *
 * @since 1.0
 */
@Component
public class AccountClient {
    private final RestClient restClient;
    private final BCryptPasswordEncoder passwordEncoder;

    /**
     * Создаёт клиент сервиса аккаунтов.
     *
     * @param userServiceRestClient настроенный OAuth2-клиент
     * @param passwordEncoder кодировщик паролей
     */
    public AccountClient(RestClient userServiceRestClient, BCryptPasswordEncoder passwordEncoder) {
        this.restClient = userServiceRestClient;
        this.passwordEncoder = passwordEncoder;
    }

    /**
     * Загружает данные пользователя по логину для аутентификации.
     *
     * @param login логин пользователя
     * @return данные пользователя для Spring Security
     * @throws RuntimeException если пользователь не найден
     */
    public UserDetails getUserForLogin(String login) {


        UserDto userDto = restClient.get()
                .uri("/api/users/login/" + login + "/auth")
                .retrieve()
                .body(UserDto.class);


        if (userDto == null) {
            throw new RuntimeException("User not found");
        }
        return UserDto.from(userDto);

    }

    /**
     * Регистрирует пользователя в сервисе аккаунтов.
     * Пароль шифруется перед отправкой запроса.
     *
     * @param form данные формы регистрации
     * @throws IllegalArgumentException при ошибке запроса со стороны клиента
     * @throws IllegalStateException если сервис аккаунтов недоступен
     */
    public void register(RegisterForm form) {
        restClient.post()
                .uri("/api/users")
                .body(new RegisterRequest(
                        form.getName(),
                        form.getLogin(),
                        form.getBirthDate(),
                        passwordEncoder.encode(form.getPassword())
                ))
                .retrieve()
                .onStatus(HttpStatusCode::is4xxClientError, (request, response) -> {
                    String msg = new String(response.getBody().readAllBytes());
                    if (msg.isBlank()) msg = "Ошибка регистрации";
                    throw new IllegalArgumentException(msg);
                })
                .onStatus(HttpStatusCode::is5xxServerError, (request, response) -> {
                    String msg = new String(response.getBody().readAllBytes());
                    if (msg.isBlank()) msg = "Сервис аккаунтов недоступен";
                    throw new IllegalStateException(msg);
                })
                .body(UserResponse.class);
    }

    /** Данные пользователя, полученные от сервиса аккаунтов. */
    public record UserDto(Long id,
                          String name,
                          String login,
                          LocalDate birthDate,
                          String password) {
        /**
         * Преобразует DTO пользователя в {@link UserDetails}.
         *
         * @param dto данные пользователя
         * @return объект данных пользователя для Spring Security
         */
        public static UserDetails from(UserDto dto) {
            return User.withUsername(dto.login)
                    .password(dto.password())
                    .roles("USER").build();
        }
    }

    /** Запрос регистрации пользователя. */
    public record RegisterRequest(
            String name,
            String login,
            LocalDate birthDate,
            String password
    ) {
    }

    /** Ответ сервиса аккаунтов после регистрации пользователя. */
    public record UserResponse(
            Long id,
            String name,
            String login,
            LocalDate birthDate
    ) {
    }
}