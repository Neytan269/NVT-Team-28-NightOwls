package rs.ac.uns.ftn.nightowls.onlykicks.controller;

import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import rs.ac.uns.ftn.nightowls.onlykicks.dto.auth.*;
import rs.ac.uns.ftn.nightowls.onlykicks.service.AuthService;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private final AuthService service;
    public AuthController(AuthService service) { this.service = service; }
    @PostMapping("/login") public LoginResponse login(@Valid @RequestBody LoginRequest request) { return service.login(request); }
    @PostMapping(value = "/register", consumes = "multipart/form-data") public RegistrationResponse register(@Valid @ModelAttribute RegisterRequest request) { return service.register(request); }
    @PostMapping("/activate") public ActivationResponse activate(@Valid @RequestBody ActivationRequest request) { return service.activate(request.token()); }
    @GetMapping("/me") public UserSessionResponse me(Authentication authentication) { return service.me(authentication.getPrincipal().toString()); }
}
