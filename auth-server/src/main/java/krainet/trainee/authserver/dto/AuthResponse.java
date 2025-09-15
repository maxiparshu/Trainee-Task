package krainet.trainee.authserver.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import lombok.extern.jackson.Jacksonized;

@Data
@AllArgsConstructor
public class AuthResponse {
    public String token;
    public String username;
    public String role;
}
