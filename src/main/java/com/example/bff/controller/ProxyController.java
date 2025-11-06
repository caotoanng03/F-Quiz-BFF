package com.example.bff.controller;

import com.example.bff.service.BffService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class ProxyController {

    private final BffService bffService;

//     Quiz Service Endpoints
    @RequestMapping(value = "/quiz/**", method = RequestMethod.GET)
    public ResponseEntity<?> proxyQuizGet(
            HttpServletRequest request, OAuth2AuthenticationToken authentication
            ) {

        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        log.info("Current authentication: {}", auth);

        String servicePath = extractPath(request, "/api/quiz");
        log.info(">>>>>>> Proxying GET request to Quiz Service: {}", servicePath);

        return bffService.callQuizService(
                servicePath,
                HttpMethod.GET,
                Object.class,
                null,
                authentication
        );
    }

    @RequestMapping(value = "/quiz/**", method = RequestMethod.POST)
    public ResponseEntity<?> proxyQuizPost(
            @RequestBody(required = false) Object body,
            HttpServletRequest request,
            OAuth2AuthenticationToken authentication) {

        String servicePath = extractPath(request, "/api/quiz");
        log.debug("Proxying POST request to Quiz Service: {}", servicePath);

        return bffService.callQuizService(
                servicePath,
                HttpMethod.POST,
                body,
                Object.class,
                authentication
        );
    }
//
//    @RequestMapping(value = "/quiz/**", method = RequestMethod.PUT)
//    public ResponseEntity<?> proxyQuizPut(
//            @RequestBody(required = false) Object body,
//            HttpServletRequest request,
//            OAuth2AuthenticationToken authentication) {
//
//        String servicePath = extractPath(request, "/api/quiz");
//        log.debug("Proxying PUT request to Quiz Service: {}", servicePath);
//
//        return bffService.callQuizService(
//                servicePath,
//                HttpMethod.PUT,
//                body,
//                Object.class,
//                authentication
//        );
//    }
//
//    @RequestMapping(value = "/quiz/**", method = RequestMethod.DELETE)
//    public ResponseEntity<?> proxyQuizDelete(
//            HttpServletRequest request,
//            OAuth2AuthenticationToken authentication) {
//
//        String servicePath = extractPath(request, "/api/quiz");
//        log.debug("Proxying DELETE request to Quiz Service: {}", servicePath);
//
//        return bffService.callQuizService(
//                servicePath,
//                HttpMethod.DELETE,
//                null,
//                Object.class,
//                authentication
//        );
//    }
//
//    // Shortlink Service Endpoints
//    @RequestMapping(value = "/shortlink/**", method = RequestMethod.GET)
//    public ResponseEntity<?> proxyShortlinkGet(
//            HttpServletRequest request,
//            OAuth2AuthenticationToken authentication) {
//
//        String servicePath = extractPath(request, "/api/shortlink");
//        log.debug("Proxying GET request to Shortlink Service: {}", servicePath);
//
//        return bffService.callShortlinkService(
//                servicePath,
//                HttpMethod.GET,
//                null,
//                Object.class,
//                authentication
//        );
//    }
//
//    @RequestMapping(value = "/shortlink/**", method = RequestMethod.POST)
//    public ResponseEntity<?> proxyShortlinkPost(
//            @RequestBody(required = false) Object body,
//            HttpServletRequest request,
//            OAuth2AuthenticationToken authentication) {
//
//        String servicePath = extractPath(request, "/api/shortlink");
//        log.debug("Proxying POST request to Shortlink Service: {}", servicePath);
//
//        return bffService.callShortlinkService(
//                servicePath,
//                HttpMethod.POST,
//                body,
//                Object.class,
//                authentication
//        );
//    }
//
//    @RequestMapping(value = "/shortlink/**", method = RequestMethod.PUT)
//    public ResponseEntity<?> proxyShortlinkPut(
//            @RequestBody(required = false) Object body,
//            HttpServletRequest request,
//            OAuth2AuthenticationToken authentication) {
//
//        String servicePath = extractPath(request, "/api/shortlink");
//        log.debug("Proxying PUT request to Shortlink Service: {}", servicePath);
//
//        return bffService.callShortlinkService(
//                servicePath,
//                HttpMethod.PUT,
//                body,
//                Object.class,
//                authentication
//        );
//    }
//
//    @RequestMapping(value = "/shortlink/**", method = RequestMethod.DELETE)
//    public ResponseEntity<?> proxyShortlinkDelete(
//            HttpServletRequest request,
//            OAuth2AuthenticationToken authentication) {
//
//        String servicePath = extractPath(request, "/api/shortlink");
//        log.debug("Proxying DELETE request to Shortlink Service: {}", servicePath);
//
//        return bffService.callShortlinkService(
//                servicePath,
//                HttpMethod.DELETE,
//                null,
//                Object.class,
//                authentication
//        );
//    }
//
    private String extractPath(HttpServletRequest request, String prefix) {
        String requestUri = request.getRequestURI();
        String queryString = request.getQueryString();

        // Remove the prefix from the URI
        String path = "/api" + requestUri.substring(prefix.length());

        // Append query string if present
        if (queryString != null && !queryString.isEmpty()) {
            path = path + "?" + queryString;
        }

        return path;
    }
}