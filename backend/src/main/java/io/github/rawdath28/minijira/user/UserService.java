package io.github.rawdath28.minijira.user;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import io.github.rawdath28.minijira.common.ConflictException;
import io.github.rawdath28.minijira.common.NotFoundException;

@Service
public class UserService {

    private final UserRepository userRepository;

    // Injection par constructeur : Spring fournit le repository tout seul
    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Transactional
    public User create(String email, String password,
                       String firstName, String lastName, Role role) {
        // Règle métier : email unique -> 409 Conflict (voir GlobalExceptionHandler)
        if (userRepository.existsByEmail(email)) {
            throw new ConflictException("Cet email est déjà utilisé");
        }
        // ⚠️ Provisoire : on hashera le mot de passe avec BCrypt
        // à l'étape Spring Security
        User user = new User(email, password, firstName, lastName, role);
        return userRepository.save(user);
    }

    @Transactional(readOnly = true)
    public List<User> findAll() {
        return userRepository.findAll();
    }

    @Transactional(readOnly = true)
    public User findById(Long id) {
        // Utilisateur absent -> 404 Not Found (voir GlobalExceptionHandler)
        return userRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Utilisateur introuvable : " + id));
    }
}
