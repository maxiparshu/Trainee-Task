package krainet.trainee.authserver.entity;

import jakarta.persistence.*;
import krainet.trainee.authserver.utils.Role;
import lombok.*;

@Entity
@Table(name = "users")
@Builder
@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name="username", nullable = false, unique = true)
    private String username;
    @Column(name="password",nullable = false)
    private String password;
    @Column(name="email", nullable = false, unique = true)
    private String email;

    @Column(name="first_name")
    private String firstName;

    @Column(name="last_name")
    private String lastName;

    @Column(nullable=false)
    @Enumerated(EnumType.STRING)
    private Role role;
}
