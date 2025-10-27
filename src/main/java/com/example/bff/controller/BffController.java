package com.example.bff.controller;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import java.util.Map;

@RestController
public class BffController {

    @GetMapping("/")
    public String home() {
        return "BFF Service is running";
    }

    @GetMapping("/api/user")
    public Map<String, Object> user(@AuthenticationPrincipal OAuth2User oauth2User) {
        return Map.of(
                "name", "caotoan",
                "email", "xx@gmail.com",
                "sub", "caotoan",
                "attributes", oauth2User.getAttributes()
        );
    }
}
