package ru.ism.accountapp.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.test.web.reactive.server.WebTestClient;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import ru.ism.accountapp.domain.Currency;
import ru.ism.accountapp.dto.ApiDtos.AccountCreateRequest;
import ru.ism.accountapp.dto.ApiDtos.AccountResponse;
import ru.ism.accountapp.dto.ApiDtos.UserUpdateRequest;
import ru.ism.accountapp.dto.ApiDtos.UserResponse;
import ru.ism.accountapp.service.AccountService;
import ru.ism.accountapp.service.UserService;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

class AccountApiContractTest {

    private AccountService accountService;
    private UserService userService;
    private WebTestClient client;

    private final LocalDateTime timestamp = LocalDateTime.of(2026, 1, 1, 10, 0);
    private final UserResponse user = new UserResponse(
            7L, "Alice", "alice", LocalDate.of(1990, 1, 1), timestamp, timestamp);
    private final AccountResponse account = new AccountResponse(
            2L, "alice", "ACC-alice-USD", new BigDecimal("25.00"), "USD", timestamp, timestamp);

    @BeforeEach
    void setUp() {
        accountService = mock(AccountService.class);
        userService = mock(UserService.class);

        var authentication = new UsernamePasswordAuthenticationToken("alice", "token");
        client = WebTestClient.bindToController(
                        new UserController(userService),
                        new AccountController(accountService))
                .webFilter((exchange, chain) -> chain.filter(
                        exchange.mutate().principal(Mono.just(authentication)).build()))
                .build();
    }

    @Test
    void getCurrentUserMatchesFrontAppProfileContract() {
        when(userService.getByLogin("alice")).thenReturn(Mono.just(user));

        client.get().uri("/api/users/login")
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.id").isEqualTo(7)
                .jsonPath("$.name").isEqualTo("Alice")
                .jsonPath("$.login").isEqualTo("alice")
                .jsonPath("$.birthDate").isEqualTo("1990-01-01")
                .jsonPath("$.createdAt").isEqualTo("2026-01-01T10:00:00");

        verify(userService).getByLogin("alice");
    }

    @Test
    void getOtherUsersMatchesFrontAppListContract() {
        when(userService.getUsersByLogin("alice")).thenReturn(Flux.just(user));

        client.get().uri("/api/users/names/others")
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$[0].login").isEqualTo("alice")
                .jsonPath("$[0].birthDate").isEqualTo("1990-01-01");

        verify(userService).getUsersByLogin("alice");
    }

    @Test
    void updateUserMatchesFrontAppRequestAndResponseContract() {
        when(userService.update(eq("alice"), any())).thenReturn(Mono.just(user));

        client.put().uri("/api/users")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue("""
                        {"name":"Alice","birthDate":"1990-01-01","password":"secret"}
                        """)
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.id").isEqualTo(7)
                .jsonPath("$.login").isEqualTo("alice")
                .jsonPath("$.birthDate").isEqualTo("1990-01-01");

        var requestCaptor = org.mockito.ArgumentCaptor.forClass(UserUpdateRequest.class);
        verify(userService).update(eq("alice"), requestCaptor.capture());
        assertEquals("Alice", requestCaptor.getValue().name());
        assertEquals(LocalDate.of(1990, 1, 1), requestCaptor.getValue().birthDate());
        assertEquals("secret", requestCaptor.getValue().password());
    }

    @Test
    void createAccountMatchesFrontAppRequestAndResponseContract() {
        when(accountService.createForUser(eq("alice"), any())).thenReturn(Mono.just(account));

        client.post().uri("/api/users/accounts")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue("""
                        {"currency":"USD","initialBalance":25.00}
                        """)
                .exchange()
                .expectStatus().isCreated()
                .expectBody()
                .jsonPath("$.id").isEqualTo(2)
                .jsonPath("$.userLogin").isEqualTo("alice")
                .jsonPath("$.number").isEqualTo("ACC-alice-USD")
                .jsonPath("$.balance").isEqualTo(25.0)
                .jsonPath("$.currency").isEqualTo("USD")
                .jsonPath("$.createdAt").isEqualTo("2026-01-01T10:00:00");

        var requestCaptor = org.mockito.ArgumentCaptor.forClass(AccountCreateRequest.class);
        verify(accountService).createForUser(eq("alice"), requestCaptor.capture());
        assertEquals(Currency.USD, requestCaptor.getValue().currency());
        assertEquals(new BigDecimal("25.00"), requestCaptor.getValue().initialBalance());
    }

    @Test
    void deleteAccountMatchesFrontAppPathContract() {
        when(accountService.deleteForUser("alice", Currency.EUR)).thenReturn(Mono.empty());

        client.delete().uri("/api/users/accounts/EUR")
                .exchange()
                .expectStatus().is2xxSuccessful();

        verify(accountService).deleteForUser("alice", Currency.EUR);
    }

    @Test
    void getUserAccountsMatchesFrontAppListContract() {
        when(accountService.findByUserLogin("alice")).thenReturn(Flux.just(account));

        client.get().uri("/api/users/accounts")
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$[0].id").isEqualTo(2)
                .jsonPath("$[0].userLogin").isEqualTo("alice")
                .jsonPath("$[0].balance").isEqualTo(25.0)
                .jsonPath("$[0].currency").isEqualTo("USD");

        verify(accountService).findByUserLogin("alice");
    }
}
