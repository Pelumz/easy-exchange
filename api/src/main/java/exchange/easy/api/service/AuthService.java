package exchange.easy.api.service;

import exchange.easy.api.common.Errors;
import exchange.easy.api.config.EasyProperties;
import exchange.easy.api.domain.StaffUser;
import exchange.easy.api.domain.StaffUserRepository;
import exchange.easy.api.security.JwtService;
import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {
    private static final Duration OTP_TTL = Duration.ofMinutes(5);
    private static final int MAX_OTP_TRIES = 5;

    private final StaffUserRepository users;
    private final PasswordEncoder encoder;
    private final JwtService jwtService;
    private final EasyProperties props;
    private final AuditService audit;
    private final Map<String, Challenge> challenges = new ConcurrentHashMap<>();

    private record Challenge(Instant expiresAt, int tries) {
    }

    public record LoginStep(boolean requiresOtp, String email, String message) {
    }

    public record Session(String accessToken, long expiresIn, Views.StaffView staff) {
    }

    public AuthService(StaffUserRepository users, PasswordEncoder encoder, JwtService jwtService,
                       EasyProperties props, AuditService audit) {
        this.users = users;
        this.encoder = encoder;
        this.jwtService = jwtService;
        this.props = props;
        this.audit = audit;
    }

    @Transactional
    public LoginStep login(String email, String password) {
        String key = email == null ? "" : email.trim().toLowerCase();
        StaffUser user = users.findByEmailIgnoreCase(key)
                .orElseThrow(() -> Errors.unauthorized("Wrong email or password"));
        if (!user.isActive()) {
            throw Errors.unauthorized("This staff account is disabled");
        }
        if (password == null || !encoder.matches(password, user.getPasswordHash())) {
            audit.recordAs(user.getEmail(), "LOGIN_FAILED", "STAFF", user.getEmail(), "Wrong password");
            throw Errors.unauthorized("Wrong email or password");
        }
        challenges.put(key, new Challenge(Instant.now().plus(OTP_TTL), 0));
        return new LoginStep(true, user.getEmail(), "Enter the 6-digit code sent to finish signing in");
    }

    @Transactional
    public Session verifyOtp(String email, String otp) {
        String key = email == null ? "" : email.trim().toLowerCase();
        Challenge challenge = challenges.get(key);
        if (challenge == null || challenge.expiresAt().isBefore(Instant.now())) {
            challenges.remove(key);
            throw Errors.unauthorized("Code expired. Sign in again");
        }
        if (!props.getDemoOtp().equals(otp == null ? "" : otp.trim())) {
            int tries = challenge.tries() + 1;
            if (tries >= MAX_OTP_TRIES) {
                challenges.remove(key);
                throw Errors.unauthorized("Too many wrong codes. Sign in again");
            }
            challenges.put(key, new Challenge(challenge.expiresAt(), tries));
            throw Errors.unauthorized("Wrong code");
        }
        challenges.remove(key);
        StaffUser user = users.findByEmailIgnoreCase(key).filter(StaffUser::isActive)
                .orElseThrow(() -> Errors.unauthorized("Wrong email or password"));
        user.setLastLoginAt(Instant.now());
        audit.recordAs(user.getEmail(), "LOGIN", "STAFF", user.getEmail(), user.getRole());
        return new Session(jwtService.issue(user), props.getJwtTtlSeconds(), Views.StaffView.of(user));
    }
}
