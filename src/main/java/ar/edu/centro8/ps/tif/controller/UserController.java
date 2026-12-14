package ar.edu.centro8.ps.tif.controller;

import java.util.LinkedHashMap;
import java.util.Map;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class UserController {

    /** Devuelve los datos del usuario logueado (Google o GitHub). */
    @GetMapping("/me")
    public Map<String, Object> me(OAuth2AuthenticationToken auth, @AuthenticationPrincipal OAuth2User user) {
        String provider = auth.getAuthorizedClientRegistrationId();

        Map<String, Object> out = new LinkedHashMap<>();
        out.put("provider", provider);
        if ("github".equals(provider)) {
            out.put("name", firstNonNull(user.getAttribute("name"), user.getAttribute("login")));
            out.put("email", user.getAttribute("email"));
            out.put("avatar", user.getAttribute("avatar_url"));
        } else {
            out.put("name", user.getAttribute("name"));
            out.put("email", user.getAttribute("email"));
            out.put("avatar", user.getAttribute("picture"));
        }
        return out;
    }

    @GetMapping("/public/ping")
    public Map<String, String> ping() {
        return Map.of("status", "ok");
    }

    private static Object firstNonNull(Object a, Object b) {
        return a != null ? a : b;
    }
}
