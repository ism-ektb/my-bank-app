package ru.ism.frontapp.client;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

@Component
public class RateClient {

    private final WebClient webClient;

    RateClient(WebClient userWebClient, @Value("${bank.currency_rate_app}") String baseUrl) {
        this.webClient = userWebClient.mutate()
                .baseUrl(baseUrl)
                .build();
    }

    public Mono<Float> getEuroRate() {
        return webClient.get()
                .uri("/rate/euro")
                .retrieve()
                .bodyToMono(Float.class);
    }

    public Mono<Float> getDollarRate() {
        return webClient.get()
                .uri("/rate/dollar")
                .retrieve()
                .bodyToMono(Float.class);
    }
}
