package krainet.trainee.authserver.controller;

import krainet.trainee.authserver.dto.UserDto;
import krainet.trainee.authserver.dto.UserEvent;
import krainet.trainee.authserver.entity.User;
import krainet.trainee.authserver.exception.ResourceNotFoundException;
import krainet.trainee.authserver.service.UserService;
import krainet.trainee.authserver.utils.EntityDtoMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.amqp.core.AmqpTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.access.prepost.PreAuthorize;
import krainet.trainee.authserver.utils.Role;
import lombok.AllArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/users")
public class UserController {
    private final UserService userService;
    private final PasswordEncoder passwordEncoder;
    private final AmqpTemplate amqpTemplate;

    @Autowired
    public UserController(UserService userService, AmqpTemplate amqpTemplate, PasswordEncoder passwordEncode){
        this.userService = userService;
        this.amqpTemplate = amqpTemplate;
        this.passwordEncoder = passwordEncode;
    }

    private Long getCurrentId() {
        Object details = SecurityContextHolder.getContext().getAuthentication().getDetails();
        return details instanceof Long ? (Long) details : null;
    }
    @Value("${app.rabbit.exchange}")
    private String exchange;
    @Value("${app.rabbit.routingKey}")
    private String routingKey;
    private void sendUserEvent(User user, String action) {
        if (user.getRole() == Role.USER) { // только для USER
            UserEvent event = new UserEvent(user.getId(), user.getUsername(), action);
            amqpTemplate.convertAndSend(exchange, routingKey, event);
        }
    }
    @Transactional
    @GetMapping("/me")
    @PreAuthorize("hasRole('ADMIN') or principal == authentication.name")
    public ResponseEntity<UserDto> getCurrentUser() throws ResourceNotFoundException {
        Long currentId = getCurrentId();
        User user = userService.findById(currentId);
        return ResponseEntity.ok(EntityDtoMapper.entityToDto(user));
    }
    @GetMapping("/all_admins")
    public ResponseEntity<List<String>> getAllAdmins() {
        List<String> users = userService.read()
                .stream()
                .filter(user -> user.getRole().equals(Role.ADMIN))
                .map(EntityDtoMapper::entityToDto)
                .map(UserDto::getEmail)
                .collect(Collectors.toList());
        return ResponseEntity.ok(users);
    }
    @GetMapping("/all")
    public ResponseEntity<List<UserDto>> getAllUsers() {
        List<UserDto> users = userService.read()
                .stream()
                .map(EntityDtoMapper::entityToDto)
                .collect(Collectors.toList());
        return ResponseEntity.ok(users);
    }

    @GetMapping("/id/{id}")
    @Transactional
    @PreAuthorize("hasRole('ADMIN') or #id == authentication.details")
    public ResponseEntity<?> getUserById(@PathVariable Long id) throws ResourceNotFoundException {
        User user = userService.findById(id);
        return ResponseEntity.ok(EntityDtoMapper.entityToDto(user));
    }

    @GetMapping("/username/{username}")
    @Transactional
    public ResponseEntity<?> getUserByUsername(@PathVariable String username) throws ResourceNotFoundException {
        User user = userService.findByUsername(username);
        return ResponseEntity.ok(EntityDtoMapper.entityToDto(user));
    }

    @PutMapping("/update")
    @Transactional
    @PreAuthorize("hasRole('ADMIN') or #userDto.id == authentication.details")
    public ResponseEntity<?> updateUser(@RequestBody UserDto userDto) throws ResourceNotFoundException {
        var oldUser = userService.findById(userDto.getId());
        var newUser = EntityDtoMapper.dtoToEntity(userDto);
        if (userService.existByUsername(newUser.getUsername()) && !oldUser.getUsername().equalsIgnoreCase(newUser.getUsername()))
            return ResponseEntity.badRequest().body("Already exist");
        if (userService.existByEmail(newUser.getEmail()) && !oldUser.getEmail().equalsIgnoreCase(newUser.getEmail()))
            return ResponseEntity.badRequest().body("Already exist");
        if (userDto.getRole() == null) {
            newUser.setRole(oldUser.getRole());
        }
        if (userDto.getUsername() == null) {
            newUser.setUsername(oldUser.getUsername());
        }
        if (userDto.getFirstName() == null) {
            newUser.setFirstName(oldUser.getFirstName());
        }
        if (userDto.getLastName() == null) {
            newUser.setLastName(oldUser.getLastName());
        }
        if (userDto.getEmail() == null) {
            newUser.setEmail(oldUser.getEmail());
        }
        if (userDto.getPassword() == null) {
            newUser.setPassword(oldUser.getPassword());
        }
        sendUserEvent(newUser, "обновлен");

        return ResponseEntity.ok(EntityDtoMapper.entityToDto(userService.update(newUser)));
    }

    @DeleteMapping("/delete/{id}")
    @Transactional
    @PreAuthorize("hasRole('ADMIN') or principal.username == @userService.findById(#id).getUsername()")
    public ResponseEntity<?> deleteUser(@PathVariable Long id) throws ResourceNotFoundException {
        var currentUsername = getCurrentId();
        User currentUser = userService.findById(currentUsername);
        if (currentUser.getRole() == Role.ADMIN && currentUser.getId().equals(id)) {
            long adminCount = userService.read().stream()
                    .filter(user -> user.getRole() == Role.ADMIN)
                    .count();
            if (adminCount <= 1) {
                return ResponseEntity.badRequest().body("Cannot delete the last admin");
            }
        }
        sendUserEvent(userService.findById(id), "удален");
        userService.delete(id);
        return ResponseEntity.ok().build();
    }
}
