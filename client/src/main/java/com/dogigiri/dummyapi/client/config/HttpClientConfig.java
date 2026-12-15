package com.dogigiri.dummyapi.client.config;

import com.tosan.tools.logger.spring.client.restclient.HttpLoggingRestClientCustomizer;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.reactive.function.client.WebClient;

/**
 * One bean per HTTP client flavour, all pointing at the same base URL.
 */
@Configuration
public class HttpClientConfig {

    @Bean
    public RestTemplate restTemplate(RestTemplateBuilder builder,
                                     @Value("${client.base-url}") String baseUrl) {
        return builder.rootUri(baseUrl).build();
    }

    @Bean
    public RestClient restClient(RestClient.Builder builder,
                                 HttpLoggingRestClientCustomizer logging,
                                 @Value("${client.base-url}") String baseUrl) {
        // The builder BeanPostProcessor already instruments the builder; this
        // explicit call only gives this client a meaningful name in the logs.
        logging.customize(builder, "dummy-api-rest-client");
        return builder.baseUrl(baseUrl).build();
    }

    @Bean
    public WebClient webClient(WebClient.Builder builder,
                               @Value("${client.base-url}") String baseUrl) {
        return builder.baseUrl(baseUrl).build();
    }
}
