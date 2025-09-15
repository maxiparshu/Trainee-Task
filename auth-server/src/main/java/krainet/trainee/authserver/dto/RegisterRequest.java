package krainet.trainee.authserver.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class RegisterRequest {
        public String username;
        public String password;
        public String email;
        public String firstName;
        public String lastName;
        public String role;
}
