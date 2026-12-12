package com.dogigiri.dummyapi.server.controller;

import com.dogigiri.dummyapi.server.dto.CreateItemRequest;
import com.dogigiri.dummyapi.server.dto.GreetingDto;
import com.dogigiri.dummyapi.server.dto.ItemDto;
import com.dogigiri.dummyapi.server.dto.MessageDto;
import com.dogigiri.dummyapi.server.exception.BadRequestException;
import com.dogigiri.dummyapi.server.exception.NotFoundException;
import com.dogigiri.dummyapi.server.support.DemoData;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.Duration;
import java.util.List;

import static org.springframework.http.MediaType.APPLICATION_FORM_URLENCODED_VALUE;
import static org.springframework.http.MediaType.APPLICATION_JSON_VALUE;

/**
 * Reactive-style endpoints on top of the MVC stack. The controller returns
 * Mono/Flux, so responses are written asynchronously by Spring MVC's reactive
 * return-value support while the server keeps using the servlet container.
 */
@RestController
@RequestMapping("/api/reactive")
public class ReactiveRestController {

    public static final String APPLICATION_NDJSON_VALUE = "application/x-ndjson";

    @GetMapping("/ping")
    public Mono<MessageDto> ping() {
        return Mono.just(DemoData.message("reactive", "pong"))
                .delayElement(Duration.ofMillis(25));
    }

    @GetMapping("/greeting")
    public Mono<GreetingDto> greeting(@RequestParam String name) {
        return Mono.fromSupplier(() -> DemoData.greeting(name, false))
                .delayElement(Duration.ofMillis(25));
    }

    @GetMapping("/items")
    public Flux<ItemDto> items(
            @RequestParam(defaultValue = "item") String name,
            @RequestParam(defaultValue = "3") int limit) {
        return Flux.fromIterable(DemoData.items(name, limit))
                .delayElements(Duration.ofMillis(75));
    }

    @GetMapping("/items/{id}")
    public Mono<ItemDto> item(
            @PathVariable long id,
            @RequestParam(defaultValue = "false") boolean verbose) {
        if (id <= 0) {
            return Mono.error(new BadRequestException("Item id must be positive", "INVALID_ITEM_ID"));
        }
        return Mono.just(DemoData.item(id, verbose))
                .delayElement(Duration.ofMillis(75));
    }

    @GetMapping("/items/tags")
    public Flux<ItemDto> itemsByTags(@RequestParam List<String> tags) {
        return Flux.fromIterable(tags)
                .delayElements(Duration.ofMillis(50))
                .map(tag -> new ItemDto((long) (tags.indexOf(tag) + 1), tag,
                        "Reactive item for tag '" + tag + "'", 1, List.of(tag)));
    }

    @PostMapping(value = "/items/form", consumes = APPLICATION_FORM_URLENCODED_VALUE)
    public Mono<ItemDto> createFromForm(
            @RequestParam String name,
            @RequestParam(defaultValue = "0") int quantity,
            @RequestParam(required = false) List<String> tags) {
        return Mono.fromSupplier(() -> DemoData.createdFromForm(name, quantity, tags))
                .delayElement(Duration.ofMillis(50));
    }

    @PostMapping(value = "/items/json", consumes = APPLICATION_JSON_VALUE)
    public Mono<ItemDto> createFromJson(@RequestBody CreateItemRequest request) {
        return Mono.fromSupplier(() -> DemoData.createdFromJson(request))
                .delayElement(Duration.ofMillis(50));
    }

    /**
     * Streams newline-delimited JSON items, one every 150 ms.
     */
    @GetMapping(value = "/stream", produces = APPLICATION_NDJSON_VALUE)
    public Flux<ItemDto> stream(@RequestParam(defaultValue = "5") int count) {
        int safeCount = Math.max(0, Math.min(count, 20));
        return Flux.interval(Duration.ofMillis(150))
                .take(safeCount)
                .map(index -> DemoData.item(index + 1, true));
    }

    @GetMapping("/error")
    public Mono<ItemDto> error() {
        return Mono.error(new NotFoundException("Reactive demo item", 404L));
    }
}
