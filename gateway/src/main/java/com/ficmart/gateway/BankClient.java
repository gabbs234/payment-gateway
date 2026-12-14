package com.ficmart.gateway;

import org.springframework.web.client.RestClient;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import java.util.Map;
@Component
public class BankClient {
    @JsonIgnoreProperties(ignoreUnknown = true)
    public record AuthResponse(@JsonProperty("authorization_id") String authorizationId){}

    private final RestClient client;

    public BankClient(
        @Value("${bank.baseUrl}") String baseUrl){
            this.client = RestClient.builder()
                .baseUrl(baseUrl)
                .build();   
        }

    public AuthResponse authorize
        (String idempotencyKey,
            Map<String, Object> body){

            return client.post()
                    .uri("/api/v1/authorizations")
                .header("Idempotency-Key", idempotencyKey)
                .body(body)
                .retrieve()
                .body(AuthResponse.class);
            }
    

}
