package ru.ism.accountapp.controller;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import ru.ism.accountapp.domain.Currency;
import ru.ism.accountapp.dto.ApiDtos;
import ru.ism.accountapp.dto.ApiDtos.AccountCreateRequest;
import ru.ism.accountapp.dto.ApiDtos.AccountResponse;
import ru.ism.accountapp.dto.ApiDtos.BalanceChangeRequest;
import ru.ism.accountapp.service.AccountService;

/**
 * REST-контроллер операций со счетами пользователей.
 * Предоставляет endpoints для создания счетов, пополнения, списания,
 * конвертации, перевода средств и получения данных счёта.
 *
 * @since 1.0
 */
@RestController
@RequestMapping("/api")
public class AccountController {

    /** @param accountService сервис операций со счетами */
    public AccountController(AccountService accountService) {
        this.accountService = accountService;
    }

    private final AccountService accountService;

    /** @param request параметры счёта @param authentication данные пользователя
     * @return созданный счёт */
    @PreAuthorize("hasRole('USER') && hasAuthority('account_write')")
    @PostMapping("/users/accounts")
    public Mono<ResponseEntity<AccountResponse>> createAccount(
            @Valid @RequestBody AccountCreateRequest request,
            Authentication authentication
    ) {
        return accountService.createForUser(authentication.getName(), request)
                .map(account -> ResponseEntity.status(HttpStatus.CREATED).body(account));
    }

    /** @param currency валюта счёта @param authentication данные пользователя
     * @return результат удаления */
    @PreAuthorize("hasRole('USER') && hasAuthority('account_write')")
    @DeleteMapping("/users/accounts/{currency}")
    public Mono<ResponseEntity<Void>> deleteAccount(
            @PathVariable Currency currency,
            Authentication authentication
    ) {
        return accountService.deleteForUser(authentication.getName(), currency)
                .map(ResponseEntity::ok);
    }

    /** @param authentication данные пользователя @return счета пользователя */
    @PreAuthorize("hasRole('USER')")
    @GetMapping("/users/accounts")
    public Flux<AccountResponse> getUserAccounts(Authentication authentication) {
        return accountService.findByUserLogin(authentication.getName());
    }

    /** @param id идентификатор счёта @return данные счёта */
    @GetMapping("/accounts/{id}")
    public Mono<ResponseEntity<AccountResponse>> getAccount(@PathVariable Long id) {
        return accountService.getById(id)
                .map(ResponseEntity::ok);
    }

    /** Пополняет счёт пользователя. */
    @PutMapping("/users/accounts/add")
    @PreAuthorize("hasRole('USER') && hasAuthority('account_write')")
    public Mono<Void> addBalance(@RequestBody BalanceChangeRequest request, Authentication authentication) {
        return accountService.addBalance(authentication.getName(), request.currency(), request.delta());

    }

    /** Списывает средства со счёта пользователя. */
    @PutMapping("/users/accounts/reduce")
    @PreAuthorize("hasRole('USER') && hasAuthority('account_write')")
    public Mono<Void> reduceBalance(@RequestBody BalanceChangeRequest request, Authentication authentication) {
        return accountService.reduceBalance(authentication.getName(), request.currency(), request.delta());
    }

    /** Конвертирует средства в другую валюту. */
    @PutMapping("/users/accounts/convert")
    @PreAuthorize("hasRole('USER') && hasAuthority('account_write')")
    public Mono<Void> convertBalance(@RequestBody ApiDtos.ConvertRequest request, Authentication authentication) {
        return accountService.convertBalance(
                request.toCurrency(),
                request.toSum(),
                request.fromSum(),
                request.fromCurrency(),
                authentication.getName());
    }

    /** Переводит средства другому пользователю. */
    @PutMapping("/users/accounts/transfer")
    @PreAuthorize("hasRole('USER') && hasAuthority('account_write')")
    public Mono<Void> transfer(@RequestBody ApiDtos.TransferRequest request, Authentication authentication){
        return accountService.transferBalance(authentication.getName(), request.toLogin(), request.currency(), request.sum());
    }


}
