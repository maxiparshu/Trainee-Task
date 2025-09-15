package krainet.trainee.authserver.dto;

public record UserEvent(Long userId, String username, String action) {}
