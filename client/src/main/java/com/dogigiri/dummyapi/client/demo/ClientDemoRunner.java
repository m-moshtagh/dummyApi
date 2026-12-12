package com.dogigiri.dummyapi.client.demo;

import com.dogigiri.dummyapi.client.dto.CreateItemRequest;
import com.dogigiri.dummyapi.client.dto.ItemDto;
import com.dogigiri.dummyapi.client.service.RestClientApiService;
import com.dogigiri.dummyapi.client.service.RestTemplateApiService;
import com.dogigiri.dummyapi.client.service.WebClientApiService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;
import org.springframework.web.reactive.function.client.WebClientException;
import org.springframework.web.reactive.function.client.WebClientResponseException;

import java.util.List;
import java.util.concurrent.Callable;

/**
 * Exercises every server endpoint through each of the three client flavours.
 * Disable it with {@code demo.enabled=false}.
 */
@Component
@ConditionalOnProperty(prefix = "demo", name = "enabled", havingValue = "true", matchIfMissing = true)
public class ClientDemoRunner implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(ClientDemoRunner.class);

    private final RestTemplateApiService restTemplateApi;
    private final RestClientApiService restClientApi;
    private final WebClientApiService webClientApi;
    private final String baseUrl;

    public ClientDemoRunner(RestTemplateApiService restTemplateApi,
                            RestClientApiService restClientApi,
                            WebClientApiService webClientApi,
                            @Value("${client.base-url}") String baseUrl) {
        this.restTemplateApi = restTemplateApi;
        this.restClientApi = restClientApi;
        this.webClientApi = webClientApi;
        this.baseUrl = baseUrl;
    }

    private static void section(String title) {
        log.debug("--- {} ---", title);
    }

    private static void show(String label, Callable<?> call) {
        try {
            Object value = call.call();
            log.debug("  {} -> {}", pad(label), value);
        } catch (Exception ex) {
            log.debug("  {} -> FAILED: {}", pad(label), describe(ex));
        }
    }

    // ------------------------------------------------------------ RestTemplate

    private static void expectError(String label, Callable<?> call) {
        try {
            call.call();
            log.debug("  {} -> ERROR: expected a failure but the call succeeded", pad(label));
        } catch (Exception ex) {
            log.debug("  {} -> expected: {}", pad(label), describe(ex));
        }
    }

    // -------------------------------------------------------------- RestClient

    private static String pad(String label) {
        return String.format("%-62s", label);
    }

    // --------------------------------------------------------------- WebClient

    private static String describe(Throwable ex) {
        if (ex instanceof WebClientResponseException webEx) {
            return describeStatus(webEx.getStatusCode(), webEx.getStatusText());
        }
        if (ex instanceof RestClientResponseException restEx) {
            return describeStatus(restEx.getStatusCode(), restEx.getStatusText());
        }
        if (ex instanceof RestClientException || ex instanceof WebClientException) {
            return ex.getClass().getSimpleName() + ": " + ex.getMessage();
        }
        return ex.getClass().getSimpleName() + ": " + ex.getMessage();
    }

    // ------------------------------------------------------------------ utils

    private static String describeStatus(HttpStatusCode status, String statusText) {
        String text = statusText;
        if (text == null || text.isBlank()) {
            HttpStatus resolved = HttpStatus.resolve(status.value());
            text = resolved == null ? "" : resolved.getReasonPhrase();
        }
        return status.value() + (text.isBlank() ? "" : " " + text);
    }

    @Override
    public void run(ApplicationArguments args) {
        if (!serverReachable()) {
            return;
        }

//        demoRestTemplate();
//        demoRestClient();
        demoWebClient();
    }

    private boolean serverReachable() {
        try {
            restTemplateApi.classicPing();
            return true;
        } catch (RestClientException ex) {
            log.debug("Server is not reachable at {}", baseUrl, ex);
            return false;
        }
    }

    private void demoRestTemplate() {
        section("RestTemplate (blocking)");

        show("GET  /api/classic/ping", restTemplateApi::classicPing);
        show("GET  /api/classic/greeting?name=Ada", () -> restTemplateApi.classicGreeting("Ada"));
        show("GET  /api/classic/greeting/optional?name=Ada&excited=true",
                () -> restTemplateApi.classicOptionalGreeting("Ada", true));
        show("GET  /api/classic/items?name=widget&limit=2",
                () -> restTemplateApi.classicItems("widget", 2));
        show("GET  /api/classic/items/tags?tags=red&tags=blue",
                () -> restTemplateApi.classicItemsByTags(List.of("red", "blue")));
        show("GET  /api/classic/items/7?verbose=true",
                () -> restTemplateApi.classicItem(7, true));
        show("POST /api/classic/items/form",
                () -> restTemplateApi.classicCreateFromForm("form-item", 5, List.of("form", "urlencoded")));
        show("POST /api/classic/items/json",
                () -> restTemplateApi.classicCreateFromJson(
                        new CreateItemRequest("json-item", "Created via JSON", 3, List.of("json"))));
        show("POST /api/classic/items/json-list",
                () -> restTemplateApi.classicCreateFromJsonList(List.of(
                        new CreateItemRequest("alpha", "First bulk item", 1, List.of("bulk")),
                        new CreateItemRequest("beta", "Second bulk item", 2, List.of("bulk")))));
        show("GET  /api/classic/headers", () -> restTemplateApi.classicHeaders("rest-template"));

        show("GET  /api/reactive/ping", restTemplateApi::reactivePing);
        show("GET  /api/reactive/greeting?name=Grace", () -> restTemplateApi.reactiveGreeting("Grace"));
        show("GET  /api/reactive/items?name=react&limit=2",
                () -> restTemplateApi.reactiveItems("react", 2));
        show("GET  /api/reactive/items/9?verbose=true", () -> restTemplateApi.reactiveItem(9, true));
        show("POST /api/reactive/items/json",
                () -> restTemplateApi.reactiveCreateFromJson(
                        new CreateItemRequest("reactive-item", "Created reactively", 4, List.of("reactor"))));
        show("GET  /api/reactive/stream?count=3 (raw NDJSON)", () -> {
            String body = restTemplateApi.reactiveStreamRaw(3);
            return body.lines().count() + " NDJSON lines";
        });

        section("RestTemplate expected errors");
        expectError("GET  /api/errors/not-found/42", () -> restTemplateApi.errorNotFound(42));
        expectError("GET  /api/errors/bad-request", restTemplateApi::errorBadRequest);
        expectError("GET  /api/errors/conflict", restTemplateApi::errorConflict);
        expectError("GET  /api/errors/boom", restTemplateApi::errorBoom);
        expectError("GET  /api/errors/missing-param", restTemplateApi::errorMissingParam);
    }

    private void demoRestClient() {
        section("RestClient (fluent blocking)");

        show("GET  /api/classic/ping", restClientApi::classicPing);
        show("GET  /api/classic/greeting?name=Ada", () -> restClientApi.classicGreeting("Ada"));
        show("GET  /api/classic/greeting/optional?name=Ada&excited=true",
                () -> restClientApi.classicOptionalGreeting("Ada", true));
        show("GET  /api/classic/items?name=widget&limit=2",
                () -> restClientApi.classicItems("widget", 2));
        show("GET  /api/classic/items/tags?tags=red&tags=blue",
                () -> restClientApi.classicItemsByTags(List.of("red", "blue")));
        show("GET  /api/classic/items/7?verbose=true", () -> restClientApi.classicItem(7, true));
        show("POST /api/classic/items/form",
                () -> restClientApi.classicCreateFromForm("form-item", 5, List.of("form", "urlencoded")));
        show("POST /api/classic/items/json",
                () -> restClientApi.classicCreateFromJson(
                        new CreateItemRequest("json-item", "Created via JSON", 3, List.of("json"))));
        show("POST /api/classic/items/json-list",
                () -> restClientApi.classicCreateFromJsonList(List.of(
                        new CreateItemRequest("alpha", "First bulk item", 1, List.of("bulk")),
                        new CreateItemRequest("beta", "Second bulk item", 2, List.of("bulk")))));
        show("GET  /api/classic/headers", () -> restClientApi.classicHeaders("rest-client"));

        show("GET  /api/reactive/ping", restClientApi::reactivePing);
        show("GET  /api/reactive/greeting?name=Grace", () -> restClientApi.reactiveGreeting("Grace"));
        show("GET  /api/reactive/items?name=react&limit=2",
                () -> restClientApi.reactiveItems("react", 2));
        show("GET  /api/reactive/items/9?verbose=true", () -> restClientApi.reactiveItem(9, true));
        show("POST /api/reactive/items/json",
                () -> restClientApi.reactiveCreateFromJson(
                        new CreateItemRequest("reactive-item", "Created reactively", 4, List.of("reactor"))));
        show("GET  /api/reactive/stream?count=3 (raw NDJSON)", () -> {
            String body = restClientApi.reactiveStreamRaw(3);
            return body.lines().count() + " NDJSON lines";
        });

        section("RestClient expected errors");
        expectError("GET  /api/errors/not-found/42", () -> restClientApi.errorNotFound(42));
        expectError("GET  /api/errors/bad-request", restClientApi::errorBadRequest);
        expectError("GET  /api/errors/conflict", restClientApi::errorConflict);
        expectError("GET  /api/errors/boom", restClientApi::errorBoom);
        expectError("GET  /api/errors/missing-param", restClientApi::errorMissingParam);
    }

    private void demoWebClient() {
        section("WebClient (reactive, blocked only for printing)");

        show("GET  /api/classic/ping", () -> webClientApi.classicPing().block());
        show("GET  /api/classic/greeting?name=Ada",
                () -> webClientApi.classicGreeting("Ada").block());
        show("GET  /api/classic/greeting/optional?name=Ada&excited=true",
                () -> webClientApi.classicOptionalGreeting("Ada", true).block());
        show("GET  /api/classic/items?name=widget&limit=2",
                () -> webClientApi.classicItems("widget", 2).collectList().block());
        show("GET  /api/classic/items/tags?tags=red&tags=blue",
                () -> webClientApi.classicItemsByTags(List.of("red", "blue")).collectList().block());
        show("GET  /api/classic/items/7?verbose=true",
                () -> webClientApi.classicItem(7, true).block());
        show("POST /api/classic/items/form",
                () -> webClientApi.classicCreateFromForm("form-item", 5, List.of("form", "urlencoded"))
                        .block());
        show("POST /api/classic/items/json",
                () -> webClientApi.classicCreateFromJson(
                        new CreateItemRequest("json-item", "Created via JSON", 3, List.of("json"))).block());
        show("POST /api/classic/items/json-list",
                () -> webClientApi.classicCreateFromJsonList(List.of(
                                new CreateItemRequest("alpha", "First bulk item", 1, List.of("bulk")),
                                new CreateItemRequest("beta", "Second bulk item", 2, List.of("bulk"))))
                        .collectList().block());
        show("GET  /api/classic/headers",
                () -> webClientApi.classicHeaders("web-client").block());

        show("GET  /api/reactive/ping", () -> webClientApi.reactivePing().block());
        show("GET  /api/reactive/greeting?name=Grace",
                () -> webClientApi.reactiveGreeting("Grace").block());
        show("GET  /api/reactive/items?name=flux&limit=2",
                () -> webClientApi.reactiveItems("flux", 2).collectList().block());
        show("GET  /api/reactive/items/9?verbose=true",
                () -> webClientApi.reactiveItem(9, true).block());
        show("POST /api/reactive/items/json",
                () -> webClientApi.reactiveCreateFromJson(
                                new CreateItemRequest("reactive-item", "Created reactively", 4, List.of("reactor")))
                        .block());
        show("GET  /api/reactive/stream?count=4 (NDJSON)", () -> {
            List<ItemDto> items = webClientApi.reactiveStream(4).collectList().block();
            return items == null ? "null"
                    : items.size() + " items: " + items.stream().map(ItemDto::getName).toList();
        });

        section("WebClient expected errors");
        expectError("GET  /api/errors/not-found/42", () -> webClientApi.errorNotFound(42).block());
        expectError("GET  /api/errors/bad-request", () -> webClientApi.errorBadRequest().block());
        expectError("GET  /api/errors/conflict", () -> webClientApi.errorConflict().block());
        expectError("GET  /api/errors/boom", () -> webClientApi.errorBoom().block());
        expectError("GET  /api/errors/missing-param", () -> webClientApi.errorMissingParam().block());
    }
}
