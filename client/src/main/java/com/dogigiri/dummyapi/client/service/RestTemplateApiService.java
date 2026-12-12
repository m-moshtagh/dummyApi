package com.dogigiri.dummyapi.client.service;

import com.dogigiri.dummyapi.client.dto.CreateItemRequest;
import com.dogigiri.dummyapi.client.dto.GreetingDto;
import com.dogigiri.dummyapi.client.dto.ItemDto;
import com.dogigiri.dummyapi.client.dto.MessageDto;
import com.dogigiri.dummyapi.client.logging.DtoLogging;
import com.dogigiri.dummyapi.client.logging.DtoTypes;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

import java.util.List;

/**
 * Blocking client built on {@link RestTemplate}.
 */
@Service
public class RestTemplateApiService {

    private static final ParameterizedTypeReference<List<ItemDto>> ITEM_LIST =
            new ParameterizedTypeReference<>() {
            };

    private final RestTemplate restTemplate;

    public RestTemplateApiService(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    // ---------------------------------------------------------------- classic

    public MessageDto classicPing() {
        return DtoLogging.call(DtoLogging.dto(null, MessageDto.class),
                () -> restTemplate.getForObject("/api/classic/ping", MessageDto.class));
    }

    public GreetingDto classicGreeting(String name) {
        return DtoLogging.call(DtoLogging.dto(null, GreetingDto.class),
                () -> restTemplate.getForObject("/api/classic/greeting?name={name}", GreetingDto.class, name));
    }

    public GreetingDto classicOptionalGreeting(String name, boolean excited) {
        return DtoLogging.call(DtoLogging.dto(null, GreetingDto.class),
                () -> restTemplate.getForObject(
                        "/api/classic/greeting/optional?name={name}&excited={excited}",
                        GreetingDto.class, name, excited));
    }

    public List<ItemDto> classicItems(String name, int limit) {
        return DtoLogging.call(DtoLogging.dto(null, DtoTypes.ITEM_LIST),
                () -> restTemplate.exchange(
                        "/api/classic/items?name={name}&limit={limit}",
                        HttpMethod.GET, null, ITEM_LIST, name, limit).getBody());
    }

    public List<ItemDto> classicItemsByTags(List<String> tags) {
        UriComponentsBuilder builder = UriComponentsBuilder.fromPath("/api/classic/items/tags");
        tags.forEach(tag -> builder.queryParam("tags", tag));
        String url = builder.build().encode().toUriString();
        return DtoLogging.call(DtoLogging.dto(null, DtoTypes.ITEM_LIST),
                () -> restTemplate.exchange(url, HttpMethod.GET, null, ITEM_LIST).getBody());
    }

    public ItemDto classicItem(long id, boolean verbose) {
        return DtoLogging.call(DtoLogging.dto(null, ItemDto.class),
                () -> restTemplate.getForObject(
                        "/api/classic/items/{id}?verbose={verbose}", ItemDto.class, id, verbose));
    }

    public ItemDto classicCreateFromForm(String name, int quantity, List<String> tags) {
        CreateItemRequest logRequest = new CreateItemRequest(name, null, quantity, tags);
        return DtoLogging.call(DtoLogging.dto(logRequest, ItemDto.class), () -> {
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);
            HttpEntity<MultiValueMap<String, String>> entity =
                    new HttpEntity<>(form(name, quantity, tags), headers);
            return restTemplate.postForObject("/api/classic/items/form", entity, ItemDto.class);
        });
    }

    public ItemDto classicCreateFromJson(CreateItemRequest request) {
        return DtoLogging.call(DtoLogging.dto(request, ItemDto.class),
                () -> restTemplate.postForObject("/api/classic/items/json", request, ItemDto.class));
    }

    public List<ItemDto> classicCreateFromJsonList(List<CreateItemRequest> requests) {
        return DtoLogging.call(DtoLogging.dto(requests, DtoTypes.ITEM_LIST), () -> {
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            ResponseEntity<List<ItemDto>> response = restTemplate.exchange(
                    "/api/classic/items/json-list", HttpMethod.POST,
                    new HttpEntity<>(requests, headers), ITEM_LIST);
            return response.getBody();
        });
    }

    public MessageDto classicHeaders(String clientName) {
        return DtoLogging.call(DtoLogging.dto(null, MessageDto.class), () -> {
            HttpHeaders headers = new HttpHeaders();
            headers.set("X-Client-Name", clientName);
            headers.set("X-Request-Id", "demo-" + clientName);
            return restTemplate.exchange("/api/classic/headers", HttpMethod.GET,
                    new HttpEntity<>(headers), MessageDto.class).getBody();
        });
    }

    // --------------------------------------------------------------- reactive

    public MessageDto reactivePing() {
        return DtoLogging.call(DtoLogging.dto(null, MessageDto.class),
                () -> restTemplate.getForObject("/api/reactive/ping", MessageDto.class));
    }

    public GreetingDto reactiveGreeting(String name) {
        return DtoLogging.call(DtoLogging.dto(null, GreetingDto.class),
                () -> restTemplate.getForObject("/api/reactive/greeting?name={name}", GreetingDto.class, name));
    }

    public List<ItemDto> reactiveItems(String name, int limit) {
        return DtoLogging.call(DtoLogging.dto(null, DtoTypes.ITEM_LIST),
                () -> restTemplate.exchange(
                        "/api/reactive/items?name={name}&limit={limit}",
                        HttpMethod.GET, null, ITEM_LIST, name, limit).getBody());
    }

    public ItemDto reactiveItem(long id, boolean verbose) {
        return DtoLogging.call(DtoLogging.dto(null, ItemDto.class),
                () -> restTemplate.getForObject(
                        "/api/reactive/items/{id}?verbose={verbose}", ItemDto.class, id, verbose));
    }

    public ItemDto reactiveCreateFromJson(CreateItemRequest request) {
        return DtoLogging.call(DtoLogging.dto(request, ItemDto.class),
                () -> restTemplate.postForObject("/api/reactive/items/json", request, ItemDto.class));
    }

    /**
     * The stream endpoint emits newline-delimited JSON, so this blocking client
     * keeps it as raw text rather than pretending it is a JSON array.
     */
    public String reactiveStreamRaw(int count) {
        HttpHeaders headers = new HttpHeaders();
        headers.setAccept(List.of(MediaType.parseMediaType("application/x-ndjson")));
        return restTemplate.exchange("/api/reactive/stream?count={count}", HttpMethod.GET,
                new HttpEntity<>(headers), String.class, count).getBody();
    }

    // ----------------------------------------------------------------- errors

    public ItemDto errorNotFound(long id) {
        return DtoLogging.call(DtoLogging.dto(null, ItemDto.class),
                () -> restTemplate.getForObject("/api/errors/not-found/{id}", ItemDto.class, id));
    }

    public MessageDto errorBadRequest() {
        return DtoLogging.call(DtoLogging.dto(null, MessageDto.class),
                () -> restTemplate.getForObject("/api/errors/bad-request", MessageDto.class));
    }

    public MessageDto errorConflict() {
        return DtoLogging.call(DtoLogging.dto(null, MessageDto.class),
                () -> restTemplate.getForObject("/api/errors/conflict", MessageDto.class));
    }

    public MessageDto errorBoom() {
        return DtoLogging.call(DtoLogging.dto(null, MessageDto.class),
                () -> restTemplate.getForObject("/api/errors/boom", MessageDto.class));
    }

    public GreetingDto errorMissingParam() {
        return DtoLogging.call(DtoLogging.dto(null, GreetingDto.class),
                () -> restTemplate.getForObject("/api/errors/missing-param", GreetingDto.class));
    }

    private static MultiValueMap<String, String> form(String name, int quantity, List<String> tags) {
        MultiValueMap<String, String> form = new LinkedMultiValueMap<>();
        form.add("name", name);
        form.add("quantity", String.valueOf(quantity));
        tags.forEach(tag -> form.add("tags", tag));
        return form;
    }
}
