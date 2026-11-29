package ru.ism.authserverapp.configuration;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.oauth2.client.*;
import org.springframework.security.oauth2.client.registration.ClientRegistration;
import org.springframework.security.oauth2.client.registration.ClientRegistrationRepository;
import org.springframework.security.oauth2.client.registration.InMemoryClientRegistrationRepository;
import org.springframework.security.oauth2.client.web.DefaultOAuth2AuthorizedClientManager;
import org.springframework.security.oauth2.client.web.OAuth2AuthorizedClientRepository;
import org.springframework.security.oauth2.client.web.client.OAuth2ClientHttpRequestInterceptor;
import org.springframework.security.oauth2.core.AuthorizationGrantType;
import org.springframework.security.oauth2.core.ClientAuthenticationMethod;
import org.springframework.web.client.RestClient;

/**
 * Конфигурация OAuth2-клиента сервера аутентификации.
 * Настраивает регистрацию клиента, получение client credentials-токена
 * и защищённый {@link RestClient} для вызова сервиса аккаунтов.
 *
 * @since 1.0
 */
@Configuration
public class AuthClientConfig {

    /**
     * Создаёт регистрацию OAuth2-клиента с grant type client credentials.
     *
     * @param path базовый адрес сервера авторизации
     * @return хранилище регистраций OAuth2-клиентов
     */
    @Bean
    public ClientRegistrationRepository clientRegistrationRepository(@Value("${bank.server_app}") String path) {
        ClientRegistration client = ClientRegistration.withRegistrationId("auth-server-client")
                .clientId("auth-server-client")
                .clientSecret("654321")
                .authorizationGrantType(AuthorizationGrantType.CLIENT_CREDENTIALS)
                .clientAuthenticationMethod(ClientAuthenticationMethod.CLIENT_SECRET_BASIC)
                .tokenUri(path + "/oauth2/token")
                .scope("server")
                .build();

        return new InMemoryClientRegistrationRepository(client);
    }

    /**
     * Создаёт менеджер авторизованных OAuth2-клиентов.
     *
     * @param clientRegistrationRepository реестр OAuth2-регистраций
     * @param authorizedClientRepository хранилище авторизованных клиентов
     * @return менеджер OAuth2-клиентов
     */
    @Bean
    public OAuth2AuthorizedClientManager authorizedClientManager(
            ClientRegistrationRepository clientRegistrationRepository,
            OAuth2AuthorizedClientRepository authorizedClientRepository) {

        OAuth2AuthorizedClientProvider provider =
                OAuth2AuthorizedClientProviderBuilder.builder()
                        .clientCredentials()
                        .build();

        DefaultOAuth2AuthorizedClientManager manager =
                new DefaultOAuth2AuthorizedClientManager(
                        clientRegistrationRepository,
                        authorizedClientRepository);

        manager.setAuthorizedClientProvider(provider);

        return manager;
    }

    /**
     * Создаёт REST-клиент для вызова сервиса аккаунтов с OAuth2-токеном.
     *
     * @param manager менеджер OAuth2-клиентов
     * @param accountAppUrl базовый адрес сервиса аккаунтов
     * @return настроенный REST-клиент
     */
    @Bean
    public RestClient userServiceRestClient(
            OAuth2AuthorizedClientManager manager,
            @Value("${bank.account_app}") String accountAppUrl) {
        OAuth2ClientHttpRequestInterceptor interceptor =
                new OAuth2ClientHttpRequestInterceptor(manager);

        interceptor.setClientRegistrationIdResolver(request -> "auth-server-client");

        return RestClient.builder()
                .baseUrl(accountAppUrl)
                .requestInterceptor(interceptor)
                .build();
    }
}
