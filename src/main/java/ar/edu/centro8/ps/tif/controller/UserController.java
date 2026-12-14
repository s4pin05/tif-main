package ar.edu.centro8.ps.tif.controller;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.ObjectProvider;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.security.oauth2.client.registration.ClientRegistration;
import org.springframework.security.oauth2.client.registration.ClientRegistrationRepository;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class UserController {

    private final ObjectProvider<ClientRegistrationRepository> clientRegistrations;

    public UserController(ObjectProvider<ClientRegistrationRepository> clientRegistrations) {
        this.clientRegistrations = clientRegistrations;
    }

    /**
     * Devuelve los datos del usuario logueado, tanto si entró por OAuth
     * (Google/GitHub) como si entró con usuario y contraseña (JWT).
     */
    @GetMapping("/me")
    public Map<String, Object> me(Authentication auth) {
        Map<String, Object> out = new LinkedHashMap<>();

        if (auth instanceof OAuth2AuthenticationToken oauth) {
            String provider = oauth.getAuthorizedClientRegistrationId();
            OAuth2User user = oauth.getPrincipal();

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
        } else {
            // Sesión autenticada con el JWT emitido por POST /auth/login.
            out.put("provider", "password");
            out.put("name", auth.getName());
            out.put("email", null);
            out.put("avatar", null);
            out.put("roles", auth.getAuthorities().stream()
                    .map(GrantedAuthority::getAuthority)
                    .toList());
        }

        return out;
    }

    /**
     * Proveedores OAuth realmente configurados. El frontend usa esta lista
     * para no mostrar botones que terminarían en un error del proveedor.
     */
    @GetMapping("/public/providers")
    public Map<String, Object> providers() {
        List<String> available = new ArrayList<>();
        ClientRegistrationRepository repository = clientRegistrations.getIfAvailable();
        if (repository != null) {
            for (String registrationId : List.of("google", "github")) {
                try {
                    ClientRegistration registration = repository.findByRegistrationId(registrationId);
                    if (registration != null && StringUtils.hasText(registration.getClientId())) {
                        available.add(registrationId);
                    }
                } catch (IllegalArgumentException ignored) {
                    // El registro no existe: el proveedor no está configurado.
                }
            }
        }
        return Map.of("providers", available);
    }

    @GetMapping("/public/ping")
    public Map<String, String> ping() {
        return Map.of("status", "ok");
    }

    private static Object firstNonNull(Object a, Object b) {
        return a != null ? a : b;
    }
}
