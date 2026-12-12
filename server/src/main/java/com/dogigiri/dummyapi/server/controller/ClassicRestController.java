package com.dogigiri.dummyapi.server.controller;

import com.dogigiri.dummyapi.server.dto.CreateItemRequest;
import com.dogigiri.dummyapi.server.dto.GreetingDto;
import com.dogigiri.dummyapi.server.dto.ItemDto;
import com.dogigiri.dummyapi.server.dto.MessageDto;
import com.dogigiri.dummyapi.server.support.DemoData;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.stream.IntStream;

import static org.springframework.http.MediaType.APPLICATION_FORM_URLENCODED_VALUE;
import static org.springframework.http.MediaType.APPLICATION_JSON_VALUE;

/**
 * Servlet-stack endpoints covering the common Spring MVC request variations:
 * no input, query parameters, multi-value query parameters, path variables,
 * form-urlencoded bodies, JSON bodies, JSON arrays and headers.
 */
@RestController
@RequestMapping("/api/classic")
public class ClassicRestController {

    @GetMapping("/ping")
    public MessageDto ping() {
        return DemoData.message("classic-mvc", "pong");
    }

    @GetMapping("/greeting")
    public GreetingDto greeting(@RequestParam String name) {
        return DemoData.greeting(name, false);
    }

    @GetMapping("/greeting/optional")
    public GreetingDto optionalGreeting(
            @RequestParam(defaultValue = "World") String name,
            @RequestParam(defaultValue = "false") boolean excited) {
        return DemoData.greeting(name, excited);
    }

    @GetMapping("/items")
    public List<ItemDto> items(
            @RequestParam(defaultValue = "item") String name,
            @RequestParam(defaultValue = "3") int limit) {
        return DemoData.items(name, limit);
    }

    @GetMapping("/items/tags")
    public List<ItemDto> itemsByTags(@RequestParam List<String> tags) {
        return IntStream.range(0, tags.size())
                .mapToObj(i -> new ItemDto((long) i + 1, tags.get(i),
                        "Item for tag '" + tags.get(i) + "'", i + 1, List.of(tags.get(i))))
                .toList();
    }

    @GetMapping("/items/{id}")
    public ItemDto item(
            @PathVariable long id,
            @RequestParam(defaultValue = "false") boolean verbose) {
        return DemoData.item(id, verbose);
    }

    @PostMapping(value = "/items/form", consumes = APPLICATION_FORM_URLENCODED_VALUE)
    public ItemDto createFromForm(
            @RequestParam String name,
            @RequestParam(defaultValue = "0") int quantity,
            @RequestParam(required = false) List<String> tags) {
        return DemoData.createdFromForm(name, quantity, tags);
    }

    @PostMapping(value = "/items/json", consumes = APPLICATION_JSON_VALUE)
    public ItemDto createFromJson(@RequestBody CreateItemRequest request) {
        return DemoData.createdFromJson(request);
    }

    @PostMapping(value = "/items/json-list", consumes = APPLICATION_JSON_VALUE)
    public List<ItemDto> createFromJsonList(@RequestBody List<CreateItemRequest> requests) {
        return requests.stream().map(DemoData::createdFromJson).toList();
    }

    @GetMapping("/headers")
    public MessageDto headers(
            @RequestHeader("X-Client-Name") String clientName,
            @RequestHeader(value = "X-Request-Id", required = false) String requestId) {
        return DemoData.message("classic-mvc",
                "Hello " + clientName + ", requestId=" + (requestId == null ? "<none>" : requestId));
    }
}
