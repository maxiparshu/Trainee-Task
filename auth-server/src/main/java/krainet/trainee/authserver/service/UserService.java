package krainet.trainee.authserver.service;

import krainet.trainee.authserver.entity.User;
import krainet.trainee.authserver.exception.ResourceNotFoundException;
import krainet.trainee.authserver.repository.UserRepository;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@AllArgsConstructor
public class UserService {
    private UserRepository repository;

    public User create(User user) {
        return repository.save(user);
    }

    public List<User> read() {
        return repository.findAll();
    }

    @Transactional
    public User update(User entity) throws ResourceNotFoundException {
        if (!repository.existsById(entity.getId())) {
            throw new ResourceNotFoundException("User with this id doesn't exist");
        }
        return repository.save(entity);
    }

    @Transactional
    public void delete(Long id) throws ResourceNotFoundException {
        if (!repository.existsById(id)) {
            throw new ResourceNotFoundException("User with this id doesn't exist");
        }
        repository.deleteById(id);
    }

    public User findById(Long id) throws ResourceNotFoundException {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User with this id doesn't exist"));
    }

    public User findByUsername(String username) throws ResourceNotFoundException {
        return repository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User with this username doesn't exist"));
    }

    public Boolean existByUsername(String username) throws ResourceNotFoundException {
        return repository.existsByUsername(username);
    }

    public Boolean existByEmail(String email) throws ResourceNotFoundException {
        return repository.existsByEmail(email);
    }
}
