package ru.ism.authserverapp.controller;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.actuate.web.exchanges.HttpExchange;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.security.web.savedrequest.RequestCache;
import org.springframework.security.web.savedrequest.SavedRequest;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import ru.ism.authserverapp.client.AccountClient;
import ru.ism.authserverapp.web.RegisterForm;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

/**
 * Контроллер страниц регистрации и входа пользователя.
 * Обрабатывает запросы по адресу {@code /auth} и взаимодействует с сервисом аккаунтов.
 *
 * @since 1.0
 */
@Controller
//@RequestMapping("/auth")
public class AuthController {

    private final AccountClient authClient;
    private final String accountUrl;
    private final AuthenticationManager authenticationManager;
    private final SecurityContextRepository securityContextRepository;
    private final RequestCache requestCache;

    /**
     * Создаёт контроллер аутентификации.
     *
     * @param authClient клиент сервиса аккаунтов
     */
    public AuthController(AccountClient authClient, @Value("${bank.front_app_out}") String accountUrl, AuthenticationManager authenticationManager, SecurityContextRepository securityContextRepository, RequestCache requestCache) {
        this.authClient = authClient;
        this.accountUrl = accountUrl;
        this.authenticationManager = authenticationManager;
        this.securityContextRepository = securityContextRepository;
        this.requestCache = requestCache;
    }

    /**
     * Показывает страницу регистрации.
     *
     * @param model модель представления
     * @return имя шаблона регистрации
     */
    @GetMapping("/register")
    public String registerPage(Model model) {
        model.addAttribute("user", new RegisterForm());
        return "register";
    }

    /**
     * Регистрирует пользователя после успешной валидации формы.
     *
     * @param form          данные регистрации
     * @param bindingResult результат валидации формы
     * @param model         модель представления
     * @return шаблон формы или redirect-путь
     */
    @PostMapping("/register")
    public String register(
            @Valid @ModelAttribute("user") RegisterForm form,
            BindingResult bindingResult,
            Model model,
            HttpServletRequest request,
            HttpServletResponse response

    ) {
        if (bindingResult.hasErrors()) {
            // При ошибках возвращаемся на ту же страницу, форма уже в модели
            return "register";
        }
        try {
            authClient.register(form);
        } catch (RuntimeException e) {
            return "redirect:/register?error=" + URLEncoder.encode("ошибка регистрации", StandardCharsets.UTF_8);
        }

        Authentication authentication = authenticationManager.authenticate(
                UsernamePasswordAuthenticationToken.unauthenticated(
                        form.getLogin(),
                        form.getPassword()
                )
        );

        SecurityContext context = SecurityContextHolder.createEmptyContext();
        context.setAuthentication(authentication);
        SecurityContextHolder.setContext(context);
        securityContextRepository.saveContext(context, request, response);

        SavedRequest savedRequest = requestCache.getRequest(request, response);
        String targetUrl = savedRequest != null
                ? savedRequest.getRedirectUrl()
                : accountUrl;

        return "redirect:" + targetUrl;
    }

    /**
     * Показывает страницу входа в систему.
     *
     * @return имя шаблона входа
     */
    @GetMapping("/login")
    public String loginPage() {
        return "login";
    }
}
