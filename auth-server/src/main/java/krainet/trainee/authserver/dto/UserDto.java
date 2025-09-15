package krainet.trainee.authserver.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Builder;
import lombok.Data;
import lombok.Getter;
import lombok.extern.jackson.Jacksonized;

@Builder
@Jacksonized
@Data
@Getter
public class UserDto {
    private Long id;

    private String password;

    private String username;

    private String email;

    private String firstName;

    private String lastName;

    private String role;
}
