package ar.edu.centro8.ps.tif.controller;

import ar.edu.centro8.ps.tif.dto.AuthLoginRequestDTO;
import ar.edu.centro8.ps.tif.dto.AuthResponseDTO;
import ar.edu.centro8.ps.tif.service.UserDetailsServiceImp;
import jakarta.validation.Valid;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;
import java.util.Set;

@RestController
@RequestMapping("/auth")
public class AuthenticationController {

    private static final Set<String> PROVIDERS = Set.of("google", "github");

    private final UserDetailsServiceImp userDetailsService;

    public AuthenticationController(UserDetailsServiceImp userDetailsService) {
        this.userDetailsService = userDetailsService;
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponseDTO> login(@RequestBody @Valid AuthLoginRequestDTO userRequest) {
        return ResponseEntity.ok(userDetailsService.loginUser(userRequest));
    }

    @GetMapping("/{provider}")
    public ResponseEntity<?> oauthLogin(@PathVariable String provider) {
        if (!PROVIDERS.contains(provider)) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("error", "Proveedor no soportado: " + provider));
        }
        return ResponseEntity.status(HttpStatus.FOUND)
                .header(HttpHeaders.LOCATION, "/oauth2/authorization/" + provider)
                .build();
    }
}