package com.example.bff.service;


import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.lang.Nullable;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClient;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClientService;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

@Slf4j
@Service
@RequiredArgsConstructor
public class BffService {

    private final OAuth2AuthorizedClientService authorizedClientService;
    private final RestTemplate restTemplate;

    @Value("${backend.services.quiz-service-url}")
    private String quizServiceUrl;

    @Value("${backend.services.shortlink-service-url}")
    private String shortlinkServiceUrl;

    public <T> ResponseEntity<T> callQuizService(
            String path,
            HttpMethod method,
            Object body,
            Class<T> responseType,
            OAuth2AuthenticationToken authentication
            ) {

        String url = quizServiceUrl + path;
        return callBackendService(url, method, body, responseType, authentication);
    }
//
//    public <T> ResponseEntity<T> callShortlinkService(
//            String path,
//            HttpMethod method,
//            Object body,
//            Class<T> responseType,
//            OAuth2AuthenticationToken authentication) {
//
//        String url = shortlinkServiceUrl + path;
//        return callBackendService(url, method, body, responseType, authentication);
//    }

    private <T> ResponseEntity<T> callBackendService(
            String url,
            HttpMethod method,
            Object body,
            Class<T> responseType,
            OAuth2AuthenticationToken authentication
            ) {
        HttpHeaders headers = new HttpHeaders();

        if (authentication != null) {
            String accessToken = getAccessToken(authentication);
            headers.setBearerAuth(accessToken);
        }


        // Only set content-type if body exists and method supports it
        if (body != null && (method == HttpMethod.POST || method == HttpMethod.PUT || method == HttpMethod.PATCH)) {
            headers.setContentType(MediaType.APPLICATION_JSON);
        }
//
//        HttpEntity<?> entity = new HttpEntity<>(body, headers);
//        HttpEntity<?> entity = new HttpEntity<>(headers);

        HttpEntity<?> entity = (body != null)
                ? new HttpEntity<>(body, headers)
                : new HttpEntity<>(headers);

        log.debug("Calling backend service: {} {}", method, url);

        return restTemplate.exchange(url, method, entity, responseType);
    }

    private String getAccessToken(OAuth2AuthenticationToken authentication) {
        OAuth2AuthorizedClient client = authorizedClientService.loadAuthorizedClient(
                authentication.getAuthorizedClientRegistrationId(),
                authentication.getName()
        );

        if (client == null) {
            throw new IllegalStateException("OAuth2 client not found");
        }

        return client.getAccessToken().getTokenValue();
    }
}
