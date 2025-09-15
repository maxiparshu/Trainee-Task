package krainet.trainee.authserver.controller;

import krainet.trainee.authserver.dto.AuthRequest;
import krainet.trainee.authserver.dto.AuthResponse;
import krainet.trainee.authserver.dto.RegisterRequest;
import krainet.trainee.authserver.dto.UserEvent;
import krainet.trainee.authserver.entity.User;
import krainet.trainee.authserver.exception.ResourceNotFoundException;
import krainet.trainee.authserver.security.JwtUtils;
import krainet.trainee.authserver.service.UserService;
import krainet.trainee.authserver.utils.Role;
import lombok.RequiredArgsConstructor;
import org.springframework.amqp.core.AmqpTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final UserService userService;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtils jwtUtils;

    private final AmqpTemplate amqpTemplate;
    @Value("${app.rabbit.exchange}")
    private String exchange;
    @Value("${app.rabbit.routingKey}")
    private String routingKey;
    private void sendUserEvent(User user) {
        if (user.getRole() == Role.USER) {
            UserEvent event = new UserEvent(user.getId(), user.getUsername(), "зарегистрирован");
            amqpTemplate.convertAndSend(exchange, routingKey, event);
        }
    }
    @Transactional
    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody RegisterRequest req) {
        try {
            if (userService.existByUsername(req.username)) {
                return ResponseEntity.badRequest().body("Username is already taken");
            }
        } catch (ResourceNotFoundException ignored) {

        }
        try {
            if (userService.existByEmail(req.email)) {
                return ResponseEntity.badRequest().body("Email already in use");
            }
        } catch (ResourceNotFoundException ignored) {

        }
        User user = User.builder()
                .username(req.username)
                .password(passwordEncoder.encode(req.password))
                .email(req.email)
                .firstName(req.firstName)
                .lastName(req.lastName)
                .role("ADMIN".equalsIgnoreCase(req.getRole())? Role.ADMIN : Role.USER).build();
        var created = userService.create(user);
        sendUserEvent(created);
        return ResponseEntity.ok("User registered");
    }


    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody AuthRequest authRequest) throws ResourceNotFoundException {
        var user = userService.findByUsername(authRequest.username);
        if (passwordEncoder.matches(authRequest.password, user.getPassword())) {
            String token = jwtUtils.generateToken(user.getUsername(), user.getRole().name(), user.getId());
            return ResponseEntity.ok(new AuthResponse(token, user.getUsername(), user.getRole().name()));
        } else {
            return ResponseEntity.status(401).body("Invalid credentials");
        }
    }

}
