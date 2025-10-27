package com.example.bff.client;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.*;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClient;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClientService;
import org.springframework.security.oauth2.core.OAuth2AccessToken;
import org.springframework.stereotype.Component;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestTemplate;

import java.util.Map;

@Slf4j
@Component
@RequiredArgsConstructor
public class OAuth2Client {

    private final RestTemplate restTemplate;
    private final OAuth2AuthorizedClientService authorizedClientService;

    public OAuth2AccessToken getAccessToken(String username, String registrationId) {
        OAuth2AuthorizedClient client = authorizedClientService
                .loadAuthorizedClient(registrationId, username);

        if (client == null) {
            log.error("No authorized client found for user: {}", username);
            return null;
        }

        return client.getAccessToken();
    }

    public Map<String, Object> getUserInfo(String accessToken, String userInfoUri) {
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(accessToken);

        HttpEntity<Void> entity = new HttpEntity<>(headers);

        ResponseEntity<Map> response = restTemplate.exchange(
                userInfoUri,
                HttpMethod.GET,
                entity,
                Map.class
        );

        return response.getBody();
    }

    public boolean validateAccessToken(OAuth2AccessToken accessToken) {
        if (accessToken == null) {
            return false;
        }

        return accessToken.getExpiresAt() != null &&
                accessToken.getExpiresAt().isAfter(java.time.Instant.now());
    }
}