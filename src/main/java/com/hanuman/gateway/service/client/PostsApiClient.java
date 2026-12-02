package com.hanuman.gateway.service.client;

import com.hanuman.gateway.dto.PostDto;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.http.MediaType;
import org.springframework.http.client.reactive.ReactorClientHttpConnector;
import org.springframework.resilience.annotation.ConcurrencyLimit;
import org.springframework.resilience.annotation.Retryable;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientRequestException;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import org.springframework.web.util.UriComponentsBuilder;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.netty.http.client.HttpClient;

import java.net.URI;
import java.time.Duration;
import java.util.concurrent.TimeoutException;

@Component
public class PostsApiClient {

    @Value("${posts-api.baseUrl}")
    private String baseUrl;
    @Value("${posts-api.timeout}")
    private Duration timeout;

    private final WebClient reactiveWebClient;

    // BaseUrl i have initialized for now apart from properties
    public PostsApiClient(WebClient.Builder webClientBuilder) {
        HttpClient httpClient = HttpClient.create()
                .responseTimeout(timeout);

        this.reactiveWebClient =
                webClientBuilder
                        .baseUrl(baseUrl)
                        .clientConnector(new ReactorClientHttpConnector(httpClient))
                        .build();
    }


    @Cacheable(value = "getPostData", key = "pathVariable")
    public Flux<PostDto> getAllPosts() {
        return reactiveWebClient
                .get()
                .uri(baseUrl + "//posts")
                .headers(headers -> {
                    headers.setContentType(MediaType.APPLICATION_JSON);
                    headers.setBearerAuth("");
                })
                .retrieve()
                .bodyToFlux(PostDto.class);
    }


    @Cacheable(value = "postData", key = "pathVariable", unless = "#result == null")
    @Retryable(maxRetriesString = "${posts-api.retry.max-retries}",
            delayString = "${posts-api.retry.delay}",
            multiplierString = "${posts-api.retry.multiplier}",
            maxDelayString = "${posts-api.retry.max-delay}",
            timeoutString = "${posts-api.timeout}",
            includes = {
                    WebClientRequestException.class,
                    WebClientResponseException.InternalServerError.class,
                    TimeoutException.class
            })
    @ConcurrencyLimit(
            limitString = "${posts-api.bulkhead.max-concurrent}",
            policy = ConcurrencyLimit.ThrottlePolicy.REJECT
    )
    public Mono<PostDto> getPostById(String pathVariable) {
        URI uri = UriComponentsBuilder.fromUriString(baseUrl)
                .path("/posts/{id}")
                .buildAndExpand(pathVariable)
                .toUri();

        return reactiveWebClient.get()
                .uri(uri)
                .headers(headers -> {
                    headers.setContentType(MediaType.APPLICATION_JSON);
                    headers.setBearerAuth("");
                })
                .retrieve()
                .bodyToMono(PostDto.class);
    }

    public Flux<PostDto> getPostsByUserId(Long userId) {
        UriComponentsBuilder.fromUriString(baseUrl)
                .path("/posts")
                .queryParam("userId")
                .buildAndExpand(userId)
                .toUri();

        return reactiveWebClient.get()
                .headers(headers -> {
                    headers.setContentType(MediaType.APPLICATION_JSON);
                    headers.setBearerAuth("");
                })
                .retrieve()
                .bodyToFlux(PostDto.class);

    }

    private Mono<String> getPostDataFallback(String pathVariable, Throwable ex) {
        return Mono.just("{\"id\": \"" + pathVariable + "\", \"status\": \"fallback\"}");
    }

}
