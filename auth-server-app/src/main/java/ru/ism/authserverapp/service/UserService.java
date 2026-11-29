package ru.ism.authserverapp.service;

import org.jspecify.annotations.NonNull;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import ru.ism.authserverapp.client.AccountClient;

/**
 * Сервис загрузки пользователя для Spring Security.
 * Получает данные пользователя из сервиса аккаунтов через {@link AccountClient}.
 *
 * @since 1.0
 */
@Service
public class UserService implements UserDetailsService {
    private final AccountClient accountClient;

    /**
     * Создаёт сервис загрузки данных пользователя.
     *
     * @param accountClient клиент сервиса аккаунтов
     */
    public UserService(AccountClient accountClient) {
        this.accountClient = accountClient;
    }

    /**
     * Загружает пользователя по логину для процесса аутентификации.
     *
     * @param username логин пользователя
     * @return данные пользователя Spring Security
     * @throws UsernameNotFoundException если пользователь не найден
     */
    @Override
    public UserDetails loadUserByUsername(@NonNull String username) throws UsernameNotFoundException {
        return accountClient.getUserForLogin(username);
    }
}
