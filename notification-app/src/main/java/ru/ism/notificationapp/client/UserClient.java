package ru.ism.notificationapp.client;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.client.ClientHttpRequestInterceptor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Component
public class UserClient {

    private final RestClient restClient;

    @Autowired
    public UserClient(@Value("${bank.account_app}") String baseURL) {
        this(RestClient.builder(), baseURL);
    }

    UserClient(RestClient.Builder restClientBuilder, String baseURL) {
        ClientHttpRequestInterceptor bearerForwarder = (request, body, execution) -> {
            var auth = SecurityContextHolder.getContext().getAuthentication();
            if (auth instanceof JwtAuthenticationToken jwtAuth) {
                request.getHeaders().setBearerAuth(jwtAuth.getToken().getTokenValue());
            }
            return execution.execute(request, body);
        };
        this.restClient = restClientBuilder
                .requestInterceptor(bearerForwarder)
                .baseUrl(baseURL)
                .build();
    }

    public UserResponse getUser(){
        return restClient.get().uri("/api/users/login")
                .retrieve()
                .requiredBody(UserResponse.class);
    }

    public record UserResponse(
            Long id,
            String name,
            String login,
            LocalDate birthDate,
            LocalDateTime createdAt,
            LocalDateTime updatedAt
    ){}
}
