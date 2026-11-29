package com.restaurant.gateway.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.server.RouterFunction;
import org.springframework.web.reactive.function.server.ServerResponse;

import java.net.URI;
import java.util.List;

import static org.springframework.web.reactive.function.server.RequestPredicates.GET;
import static org.springframework.web.reactive.function.server.RouterFunctions.route;

@Configuration
public class RootRedirectConfig {

    @Value("${USER_SERVICE_URI:}")
    private String userServiceUri;

    @Value("${MENU_SERVICE_URI:}")
    private String menuServiceUri;

    @Value("${ORDER_SERVICE_URI:}")
    private String orderServiceUri;

    @Value("${KITCHEN_BATCH_SERVICE_URI:}")
    private String kitchenBatchServiceUri;

    private final WebClient webClient = WebClient.create();

    @Bean
    RouterFunction<ServerResponse> rootRedirectRouter() {
        return route(GET("/"), req -> {
            wakeDownstreamServices();
            return ServerResponse.temporaryRedirect(URI.create("/swagger-ui.html")).build();
        });
    }

    private void wakeDownstreamServices() {
        List.of(userServiceUri, menuServiceUri, orderServiceUri, kitchenBatchServiceUri).stream()
                .filter(uri -> uri != null && uri.startsWith("http"))
                .forEach(uri -> webClient.get()
                        .uri(uri + "/v3/api-docs")
                        .retrieve()
                        .toBodilessEntity()
                        .onErrorComplete()
                        .subscribe());
    }
}
