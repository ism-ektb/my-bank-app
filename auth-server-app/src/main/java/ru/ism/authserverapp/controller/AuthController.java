package ru.ism.authserverapp.controller;

import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Value;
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

    /**
     * Создаёт контроллер аутентификации.
     *
     * @param authClient клиент сервиса аккаунтов
     */
    public AuthController(AccountClient authClient, @Value("${bank.front_app_out}") String accountUrl) {
        this.authClient = authClient;
        this.accountUrl = accountUrl;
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
     * @param form данные регистрации
     * @param bindingResult результат валидации формы
     * @param model модель представления
     * @return шаблон формы или redirect-путь
     */
    @PostMapping("/register")
    public String register(
            @Valid @ModelAttribute("user") RegisterForm form,
            BindingResult bindingResult,
            Model model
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
        return "redirect:" + accountUrl;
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
