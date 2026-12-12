package com.dogigiri.dummyapi.client.service;

import com.dogigiri.dummyapi.client.dto.CreateItemRequest;
import com.dogigiri.dummyapi.client.dto.GreetingDto;
import com.dogigiri.dummyapi.client.dto.ItemDto;
import com.dogigiri.dummyapi.client.dto.MessageDto;
import com.dogigiri.dummyapi.client.logging.DtoLogging;
import com.dogigiri.dummyapi.client.logging.DtoTypes;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestClient;

import java.util.List;

/**
 * Blocking client built on the fluent {@link RestClient} API.
 */
@Service
public class RestClientApiService {

    private static final ParameterizedTypeReference<List<ItemDto>> ITEM_LIST =
            new ParameterizedTypeReference<>() {
            };

    private final RestClient restClient;

    public RestClientApiService(RestClient restClient) {
        this.restClient = restClient;
    }

    // ---------------------------------------------------------------- classic

    public MessageDto classicPing() {
        return DtoLogging.call(DtoLogging.dto(null, MessageDto.class),
                () -> restClient.get().uri("/api/classic/ping")
                        .retrieve().body(MessageDto.class));
    }

    public GreetingDto classicGreeting(String name) {
        return DtoLogging.call(DtoLogging.dto(null, GreetingDto.class),
                () -> restClient.get()
                        .uri(builder -> builder.path("/api/classic/greeting").queryParam("name", name).build())
                        .retrieve().body(GreetingDto.class));
    }

    public GreetingDto classicOptionalGreeting(String name, boolean excited) {
        return DtoLogging.call(DtoLogging.dto(null, GreetingDto.class),
                () -> restClient.get()
                        .uri(builder -> builder.path("/api/classic/greeting/optional")
                                .queryParam("name", name)
                                .queryParam("excited", excited)
                                .build())
                        .retrieve().body(GreetingDto.class));
    }

    public List<ItemDto> classicItems(String name, int limit) {
        return DtoLogging.call(DtoLogging.dto(null, DtoTypes.ITEM_LIST),
                () -> restClient.get()
                        .uri(builder -> builder.path("/api/classic/items")
                                .queryParam("name", name)
                                .queryParam("limit", limit)
                                .build())
                        .retrieve().body(ITEM_LIST));
    }

    public List<ItemDto> classicItemsByTags(List<String> tags) {
        return DtoLogging.call(DtoLogging.dto(null, DtoTypes.ITEM_LIST),
                () -> restClient.get()
                        .uri(builder -> {
                            builder.path("/api/classic/items/tags");
                            tags.forEach(tag -> builder.queryParam("tags", tag));
                            return builder.build();
                        })
                        .retrieve().body(ITEM_LIST));
    }

    public ItemDto classicItem(long id, boolean verbose) {
        return DtoLogging.call(DtoLogging.dto(null, ItemDto.class),
                () -> restClient.get()
                        .uri(builder -> builder.path("/api/classic/items/{id}")
                                .queryParam("verbose", verbose)
                                .build(id))
                        .retrieve().body(ItemDto.class));
    }

    public ItemDto classicCreateFromForm(String name, int quantity, List<String> tags) {
        CreateItemRequest logRequest = new CreateItemRequest(name, null, quantity, tags);
        return DtoLogging.call(DtoLogging.dto(logRequest, ItemDto.class),
                () -> restClient.post()
                        .uri("/api/classic/items/form")
                        .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                        .body(form(name, quantity, tags))
                        .retrieve().body(ItemDto.class));
    }

    public ItemDto classicCreateFromJson(CreateItemRequest request) {
        return DtoLogging.call(DtoLogging.dto(request, ItemDto.class),
                () -> restClient.post()
                        .uri("/api/classic/items/json")
                        .contentType(MediaType.APPLICATION_JSON)
                        .body(request)
                        .retrieve().body(ItemDto.class));
    }

    public List<ItemDto> classicCreateFromJsonList(List<CreateItemRequest> requests) {
        return DtoLogging.call(DtoLogging.dto(requests, DtoTypes.ITEM_LIST),
                () -> restClient.post()
                        .uri("/api/classic/items/json-list")
                        .contentType(MediaType.APPLICATION_JSON)
                        .body(requests)
                        .retrieve().body(ITEM_LIST));
    }

    public MessageDto classicHeaders(String clientName) {
        return DtoLogging.call(DtoLogging.dto(null, MessageDto.class),
                () -> restClient.get()
                        .uri("/api/classic/headers")
                        .header("X-Client-Name", clientName)
                        .header("X-Request-Id", "demo-" + clientName)
                        .retrieve().body(MessageDto.class));
    }

    // --------------------------------------------------------------- reactive

    public MessageDto reactivePing() {
        return DtoLogging.call(DtoLogging.dto(null, MessageDto.class),
                () -> restClient.get().uri("/api/reactive/ping")
                        .retrieve().body(MessageDto.class));
    }

    public GreetingDto reactiveGreeting(String name) {
        return DtoLogging.call(DtoLogging.dto(null, GreetingDto.class),
                () -> restClient.get()
                        .uri(builder -> builder.path("/api/reactive/greeting").queryParam("name", name).build())
                        .retrieve().body(GreetingDto.class));
    }

    public List<ItemDto> reactiveItems(String name, int limit) {
        return DtoLogging.call(DtoLogging.dto(null, DtoTypes.ITEM_LIST),
                () -> restClient.get()
                        .uri(builder -> builder.path("/api/reactive/items")
                                .queryParam("name", name)
                                .queryParam("limit", limit)
                                .build())
                        .retrieve().body(ITEM_LIST));
    }

    public ItemDto reactiveItem(long id, boolean verbose) {
        return DtoLogging.call(DtoLogging.dto(null, ItemDto.class),
                () -> restClient.get()
                        .uri(builder -> builder.path("/api/reactive/items/{id}")
                                .queryParam("verbose", verbose)
                                .build(id))
                        .retrieve().body(ItemDto.class));
    }

    public ItemDto reactiveCreateFromJson(CreateItemRequest request) {
        return DtoLogging.call(DtoLogging.dto(request, ItemDto.class),
                () -> restClient.post()
                        .uri("/api/reactive/items/json")
                        .contentType(MediaType.APPLICATION_JSON)
                        .body(request)
                        .retrieve().body(ItemDto.class));
    }

    public String reactiveStreamRaw(int count) {
        return restClient.get()
                .uri(builder -> builder.path("/api/reactive/stream").queryParam("count", count).build())
                .accept(MediaType.parseMediaType("application/x-ndjson"))
                .retrieve().body(String.class);
    }

    // ----------------------------------------------------------------- errors

    public ItemDto errorNotFound(long id) {
        return DtoLogging.call(DtoLogging.dto(null, ItemDto.class),
                () -> restClient.get().uri("/api/errors/not-found/{id}", id)
                        .retrieve().body(ItemDto.class));
    }

    public MessageDto errorBadRequest() {
        return DtoLogging.call(DtoLogging.dto(null, MessageDto.class),
                () -> restClient.get().uri("/api/errors/bad-request")
                        .retrieve().body(MessageDto.class));
    }

    public MessageDto errorConflict() {
        return DtoLogging.call(DtoLogging.dto(null, MessageDto.class),
                () -> restClient.get().uri("/api/errors/conflict")
                        .retrieve().body(MessageDto.class));
    }

    public MessageDto errorBoom() {
        return DtoLogging.call(DtoLogging.dto(null, MessageDto.class),
                () -> restClient.get().uri("/api/errors/boom")
                        .retrieve().body(MessageDto.class));
    }

    public GreetingDto errorMissingParam() {
        return DtoLogging.call(DtoLogging.dto(null, GreetingDto.class),
                () -> restClient.get().uri("/api/errors/missing-param")
                        .retrieve().body(GreetingDto.class));
    }

    private static MultiValueMap<String, String> form(String name, int quantity, List<String> tags) {
        MultiValueMap<String, String> form = new LinkedMultiValueMap<>();
        form.add("name", name);
        form.add("quantity", String.valueOf(quantity));
        tags.forEach(tag -> form.add("tags", tag));
        return form;
    }
}
