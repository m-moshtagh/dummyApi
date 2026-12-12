package com.dogigiri.dummyapi.server.controller;

import com.dogigiri.dummyapi.server.dto.CreateItemRequest;
import com.dogigiri.dummyapi.server.dto.GreetingDto;
import com.dogigiri.dummyapi.server.dto.ItemDto;
import com.dogigiri.dummyapi.server.dto.MessageDto;
import com.dogigiri.dummyapi.server.exception.BadRequestException;
import com.dogigiri.dummyapi.server.exception.ConflictException;
import com.dogigiri.dummyapi.server.exception.NotFoundException;
import com.dogigiri.dummyapi.server.support.DemoData;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import static org.springframework.http.MediaType.APPLICATION_JSON_VALUE;

/**
 * Endpoints that intentionally fail, to demonstrate how the global exception
 * handler turns exceptions into a consistent {@code ApiError} response.
 */
@RestController
@RequestMapping("/api/errors")
public class ErrorDemoController {

    @GetMapping("/not-found/{id}")
    public ItemDto notFound(@PathVariable long id) {
        throw new NotFoundException("Item", id);
    }

    @GetMapping("/bad-request")
    public MessageDto badRequest() {
        throw new BadRequestException("The bad-request demo endpoint always fails with 400", "DEMO_BAD_REQUEST");
    }

    @GetMapping("/conflict")
    public MessageDto conflict() {
        throw new ConflictException("A demo conflict occurred", "DEMO_CONFLICT");
    }

    @GetMapping("/boom")
    public MessageDto boom() {
        throw new IllegalStateException("Intentional demo failure");
    }

    /**
     * Calls without the required {@code name} query parameter are rejected by
     * Spring and mapped to a 400 ApiError by the global handler.
     */
    @GetMapping("/missing-param")
    public GreetingDto missingParam(@RequestParam String name) {
        return DemoData.greeting(name, false);
    }

    /**
     * Intended to be called with a body that is not valid JSON, so the global
     * handler can map {@code HttpMessageNotReadableException} to a 400.
     */
    @PostMapping(value = "/malformed-json", consumes = APPLICATION_JSON_VALUE)
    public MessageDto malformedJson(@RequestBody CreateItemRequest request) {
        return DemoData.message("errors", "This endpoint is only useful with an invalid JSON body");
    }
}
