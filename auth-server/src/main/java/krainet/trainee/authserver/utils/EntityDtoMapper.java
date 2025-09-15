package krainet.trainee.authserver.utils;


import krainet.trainee.authserver.dto.UserDto;
import krainet.trainee.authserver.entity.User;

public class EntityDtoMapper {
    static public User dtoToEntity(UserDto dto) {

        return User.builder()
                .id(dto.getId() != null ? dto.getId() : null)
                .firstName(dto.getFirstName())
                .password(dto.getPassword())
                .username(dto.getUsername())
                .lastName(dto.getLastName())
                .email(dto.getEmail())
                .role("ADMIN".equalsIgnoreCase(dto.getRole())? Role.ADMIN : Role.USER)
                .build();
    }

    static public UserDto entityToDto(User user) {

        return UserDto.builder()
                .id(user.getId())
                .firstName(user.getFirstName())
                .username(user.getUsername())
                .lastName(user.getLastName())
                .email(user.getEmail())
                .role(user.getRole().toString())
                .build();
    }
}
