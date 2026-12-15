package com.dogigiri.dummyapi.client.service;

import com.tosan.tools.logger.core.dto.HttpLogDto;
import com.dogigiri.dummyapi.client.dto.CreateItemRequest;
import com.dogigiri.dummyapi.client.dto.GreetingDto;
import com.dogigiri.dummyapi.client.dto.ItemDto;
import com.dogigiri.dummyapi.client.dto.MessageDto;
import com.dogigiri.dummyapi.client.logging.DtoLogging;
import com.dogigiri.dummyapi.client.logging.DtoTypes;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.reactive.function.BodyInserters;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.List;

/**
 * Non-blocking client built on {@link WebClient}. Every method returns a
 * Mono/Flux; the demo blocks only when it wants to print a result.
 */
@Service
public class WebClientApiService {

    private final WebClient webClient;

    public WebClientApiService(WebClient webClient) {
        this.webClient = webClient;
    }

    // ---------------------------------------------------------------- classic

    public Mono<MessageDto> classicPing() {
        return webClient.get().uri("/api/classic/ping")
                .attribute(HttpLogDto.ATTRIBUTE, DtoLogging.dto(null, MessageDto.class))
                .retrieve().bodyToMono(MessageDto.class);
    }

    public Mono<GreetingDto> classicGreeting(String name) {
        return webClient.get()
                .uri(builder -> builder.path("/api/classic/greeting").queryParam("name", name).build())
                .attribute(HttpLogDto.ATTRIBUTE, DtoLogging.dto(null, GreetingDto.class))
                .retrieve().bodyToMono(GreetingDto.class);
    }

    public Mono<GreetingDto> classicOptionalGreeting(String name, boolean excited) {
        return webClient.get()
                .uri(builder -> builder.path("/api/classic/greeting/optional")
                        .queryParam("name", name)
                        .queryParam("excited", excited)
                        .build())
                .attribute(HttpLogDto.ATTRIBUTE, DtoLogging.dto(null, GreetingDto.class))
                .retrieve().bodyToMono(GreetingDto.class);
    }

    public Flux<ItemDto> classicItems(String name, int limit) {
        return webClient.get()
                .uri(builder -> builder.path("/api/classic/items")
                        .queryParam("name", name)
                        .queryParam("limit", limit)
                        .build())
                .attribute(HttpLogDto.ATTRIBUTE, DtoLogging.dto(null, DtoTypes.ITEM_LIST))
                .retrieve().bodyToFlux(ItemDto.class);
    }

    public Flux<ItemDto> classicItemsByTags(List<String> tags) {
        return webClient.get()
                .uri(builder -> {
                    builder.path("/api/classic/items/tags");
                    tags.forEach(tag -> builder.queryParam("tags", tag));
                    return builder.build();
                })
                .attribute(HttpLogDto.ATTRIBUTE, DtoLogging.dto(null, DtoTypes.ITEM_LIST))
                .retrieve().bodyToFlux(ItemDto.class);
    }

    public Mono<ItemDto> classicItem(long id, boolean verbose) {
        return webClient.get()
                .uri(builder -> builder.path("/api/classic/items/{id}")
                        .queryParam("verbose", verbose)
                        .build(id))
                .attribute(HttpLogDto.ATTRIBUTE, DtoLogging.dto(null, ItemDto.class))
                .retrieve().bodyToMono(ItemDto.class);
    }

    public Mono<ItemDto> classicCreateFromForm(String name, int quantity, List<String> tags) {
        CreateItemRequest logRequest = new CreateItemRequest(name, null, quantity, tags);
        return webClient.post()
                .uri("/api/classic/items/form")
                .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                .body(BodyInserters.fromFormData(form(name, quantity, tags)))
                .attribute(HttpLogDto.ATTRIBUTE, DtoLogging.dto(logRequest, ItemDto.class))
                .retrieve().bodyToMono(ItemDto.class);
    }

    public Mono<ItemDto> classicCreateFromJson(CreateItemRequest request) {
        return webClient.post()
                .uri("/api/classic/items/json")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(request)
                .attribute(HttpLogDto.ATTRIBUTE, DtoLogging.dto(request, ItemDto.class))
                .retrieve().bodyToMono(ItemDto.class);
    }

    public Flux<ItemDto> classicCreateFromJsonList(List<CreateItemRequest> requests) {
        return webClient.post()
                .uri("/api/classic/items/json-list")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(requests)
                .attribute(HttpLogDto.ATTRIBUTE, DtoLogging.dto(requests, DtoTypes.ITEM_LIST))
                .retrieve().bodyToFlux(ItemDto.class);
    }

    public Mono<MessageDto> classicHeaders(String clientName) {
        return webClient.get()
                .uri("/api/classic/headers")
                .header("X-Client-Name", clientName)
                .header("X-Request-Id", "demo-" + clientName)
                .attribute(HttpLogDto.ATTRIBUTE, DtoLogging.dto(null, MessageDto.class))
                .retrieve().bodyToMono(MessageDto.class);
    }

    // --------------------------------------------------------------- reactive

    public Mono<MessageDto> reactivePing() {
        return webClient.get().uri("/api/reactive/ping")
                .attribute(HttpLogDto.ATTRIBUTE, DtoLogging.dto(null, MessageDto.class))
                .retrieve().bodyToMono(MessageDto.class);
    }

    public Mono<GreetingDto> reactiveGreeting(String name) {
        return webClient.get()
                .uri(builder -> builder.path("/api/reactive/greeting").queryParam("name", name).build())
                .attribute(HttpLogDto.ATTRIBUTE, DtoLogging.dto(null, GreetingDto.class))
                .retrieve().bodyToMono(GreetingDto.class);
    }

    public Flux<ItemDto> reactiveItems(String name, int limit) {
        return webClient.get()
                .uri(builder -> builder.path("/api/reactive/items")
                        .queryParam("name", name)
                        .queryParam("limit", limit)
                        .build())
                .attribute(HttpLogDto.ATTRIBUTE, DtoLogging.dto(null, DtoTypes.ITEM_LIST))
                .retrieve().bodyToFlux(ItemDto.class);
    }

    public Mono<ItemDto> reactiveItem(long id, boolean verbose) {
        return webClient.get()
                .uri(builder -> builder.path("/api/reactive/items/{id}")
                        .queryParam("verbose", verbose)
                        .build(id))
                .attribute(HttpLogDto.ATTRIBUTE, DtoLogging.dto(null, ItemDto.class))
                .retrieve().bodyToMono(ItemDto.class);
    }

    public Mono<ItemDto> reactiveCreateFromJson(CreateItemRequest request) {
        return webClient.post()
                .uri("/api/reactive/items/json")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(request)
                .attribute(HttpLogDto.ATTRIBUTE, DtoLogging.dto(request, ItemDto.class))
                .retrieve().bodyToMono(ItemDto.class);
    }

    /**
     * Consumes the newline-delimited JSON stream as a Flux of items.
     * Body capture intentionally remains raw/omitted for NDJSON.
     */
    public Flux<ItemDto> reactiveStream(int count) {
        return webClient.get()
                .uri(builder -> builder.path("/api/reactive/stream").queryParam("count", count).build())
                .accept(MediaType.parseMediaType("application/x-ndjson"))
                .retrieve().bodyToFlux(ItemDto.class);
    }

    // ----------------------------------------------------------------- errors

    public Mono<ItemDto> errorNotFound(long id) {
        return webClient.get().uri("/api/errors/not-found/{id}", id)
                .attribute(HttpLogDto.ATTRIBUTE, DtoLogging.dto(null, ItemDto.class))
                .retrieve().bodyToMono(ItemDto.class);
    }

    public Mono<MessageDto> errorBadRequest() {
        return webClient.get().uri("/api/errors/bad-request")
                .attribute(HttpLogDto.ATTRIBUTE, DtoLogging.dto(null, MessageDto.class))
                .retrieve().bodyToMono(MessageDto.class);
    }

    public Mono<MessageDto> errorConflict() {
        return webClient.get().uri("/api/errors/conflict")
                .attribute(HttpLogDto.ATTRIBUTE, DtoLogging.dto(null, MessageDto.class))
                .retrieve().bodyToMono(MessageDto.class);
    }

    public Mono<MessageDto> errorBoom() {
        return webClient.get().uri("/api/errors/boom")
                .attribute(HttpLogDto.ATTRIBUTE, DtoLogging.dto(null, MessageDto.class))
                .retrieve().bodyToMono(MessageDto.class);
    }

    public Mono<GreetingDto> errorMissingParam() {
        return webClient.get().uri("/api/errors/missing-param")
                .attribute(HttpLogDto.ATTRIBUTE, DtoLogging.dto(null, GreetingDto.class))
                .retrieve().bodyToMono(GreetingDto.class);
    }

    private static MultiValueMap<String, String> form(String name, int quantity, List<String> tags) {
        MultiValueMap<String, String> form = new LinkedMultiValueMap<>();
        form.add("name", name);
        form.add("quantity", String.valueOf(quantity));
        tags.forEach(tag -> form.add("tags", tag));
        return form;
    }
}
