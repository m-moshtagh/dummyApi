package com.dogigiri.dummyapi.server.support;

import com.dogigiri.dummyapi.server.dto.CreateItemRequest;
import com.dogigiri.dummyapi.server.dto.GreetingDto;
import com.dogigiri.dummyapi.server.dto.ItemDto;
import com.dogigiri.dummyapi.server.dto.MessageDto;

import java.time.Instant;
import java.util.List;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.IntStream;

/**
 * Builds deterministic demo responses. The server is intentionally stateless:
 * every request describes the data it wants and the response echoes it back.
 */
public final class DemoData {

    private static final AtomicLong CREATED_ID = new AtomicLong(1000);

    private DemoData() {
    }

    public static MessageDto message(String service, String message) {
        return new MessageDto(service, message, Instant.now());
    }

    public static GreetingDto greeting(String name, boolean excited) {
        String greeting = "Hello, " + name + (excited ? "!!!" : ".");
        return new GreetingDto(name, greeting);
    }

    public static List<ItemDto> items(String name, int limit) {
        String base = (name == null || name.isBlank()) ? "item" : name;
        int safeLimit = Math.max(0, Math.min(limit, 50));
        return IntStream.rangeClosed(1, safeLimit)
                .mapToObj(i -> new ItemDto((long) i, base + "-" + i,
                        "Generated " + base + " #" + i, i * 2, List.of("dummy", base)))
                .toList();
    }

    public static ItemDto item(long id, boolean verbose) {
        String description = verbose ? "Verbose description for item " + id : "Item " + id;
        return new ItemDto(id, "item-" + id, description,
                (int) Math.min(Integer.MAX_VALUE, id * 2), List.of("dummy", "lookup"));
    }

    public static ItemDto createdFromJson(CreateItemRequest request) {
        String name = (request.getName() == null || request.getName().isBlank()) ? "unnamed" : request.getName();
        int quantity = request.getQuantity() == null ? 0 : request.getQuantity();
        List<String> tags = request.getTags() == null ? List.of() : List.copyOf(request.getTags());
        String description = request.getDescription() == null ? "Created from JSON" : request.getDescription();
        return new ItemDto(CREATED_ID.incrementAndGet(), name, description, quantity, tags);
    }

    public static ItemDto createdFromForm(String name, int quantity, List<String> tags) {
        return new ItemDto(CREATED_ID.incrementAndGet(), name, "Created from form data", quantity,
                tags == null ? List.of() : List.copyOf(tags));
    }
}
