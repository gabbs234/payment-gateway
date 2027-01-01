package com.ficmart.gateway;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.time.Duration;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;

@Component
public class BankClient {

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record AuthResponse(
            @JsonProperty("authorization_id") String authorizationId) {
    }

    private static final int MAX_ATTEMPTS = 4;

    private final RestClient client;

    public BankClient(
            @Value("${bank.base-url}") String baseUrl) {
        var factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(Duration.ofSeconds(3));
        factory.setReadTimeout(Duration.ofSeconds(5));
        this.client = RestClient.builder()
                .baseUrl(baseUrl)
                .requestFactory(factory)
                .build();
    }

    public AuthResponse authorize(
            String idempotencyKey,
            Map<String, Object> body) {
        for (int attempt = 1;; attempt++) {
            try {
                return client.post()
                        .uri("/api/v1/authorizations")
                        .header("Idempotency-Key", idempotencyKey)
                        .body(body)
                        .retrieve()
                        .body(AuthResponse.class);
            } catch (HttpClientErrorException e) {
                // 4xx: final no, never retry
                throw new Exceptions.BankRejectedException(
                        e.getResponseBodyAsString());
            } catch (RestClientException e) {
                // 5xx or timeout: maybe try again
                if (attempt >= MAX_ATTEMPTS) {
                    throw new Exceptions.BankUnavailableException(
                            "Bank unavailable after "
                                    + attempt + " attempts");
                }
                waitBeforeRetry(attempt);
            }
        }
    }

    private void waitBeforeRetry(int attempt) {
        long base = 200L * (1L << (attempt - 1));
        long jitter = ThreadLocalRandom.current()
                .nextLong(0, 100);
        try {
            Thread.sleep(base + jitter);
        } catch (InterruptedException ie) {
            Thread.currentThread().interrupt();
        }
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record CaptureResponse(
            @JsonProperty("capture_id") String captureId) {
    }

    public CaptureResponse capture(
            String idempotencyKey,
            Map<String, Object> body) {
        try {
            return client.post()
                    .uri("/api/v1/captures")
                    .header("Idempotency-Key", idempotencyKey)
                    .body(body)
                    .retrieve()
                    .body(CaptureResponse.class);
        } catch (HttpClientErrorException e) {
            throw new Exceptions.BankRejectedException(
                    e.getResponseBodyAsString());
        } catch (HttpServerErrorException
                | ResourceAccessException e) {
            throw new Exceptions.BankUnavailableException(
                    "Bank unavailable");
        }
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record VoidResponse(
        @JsonProperty("void_id")
        String voidId) {}
    
    public VoidResponse voidAuth(
        String idempotencyKey,
        Map<String, Object> body) {
            try{
                return client.post()
                .uri("api/v1/voids")
                .header("Idempotency-Key", idempotencyKey)
                .body(body)
                .retrieve()
                .body(VoidResponse.class);

            } catch(HttpClientErrorException e) {
                throw new Exceptions.BankRejectedException(e.getResponseBodyAsString());
               
            } catch (RestClientException e) {
                throw new Exceptions.BankUnavailableException("Bank unavailable");
            }
        }

}
