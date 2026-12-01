package exchange.easy.api.web;

import exchange.easy.api.service.AuthService;
import exchange.easy.api.service.Requests;
import jakarta.validation.Valid;
import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1")
public class AuthController {
    private final AuthService auth;

    public AuthController(AuthService auth) {
        this.auth = auth;
    }

    @GetMapping("/health")
    Map<String, Object> health() {
        return Map.of("status", "UP", "product", "EasyExchange");
    }

    @PostMapping("/auth/login")
    AuthService.LoginStep login(@Valid @RequestBody Requests.Login body) {
        return auth.login(body.email(), body.password());
    }

    @PostMapping("/auth/verify-otp")
    AuthService.Session verify(@Valid @RequestBody Requests.VerifyOtp body) {
        return auth.verifyOtp(body.email(), body.otp());
    }
}
