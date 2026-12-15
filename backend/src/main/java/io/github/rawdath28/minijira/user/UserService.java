package io.github.rawdath28.minijira.user;

import java.util.List;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import io.github.rawdath28.minijira.common.ConflictException;
import io.github.rawdath28.minijira.common.NotFoundException;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    // Injection par constructeur : Spring fournit les dépendances tout seul
    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public User create(String email, String password,
                       String firstName, String lastName, Role role) {
        // Règle métier : email unique -> 409 Conflict (voir GlobalExceptionHandler)
        if (userRepository.existsByEmail(email)) {
            throw new ConflictException("Cet email est déjà utilisé");
        }
        // On ne stocke JAMAIS le mot de passe en clair : seulement son hash BCrypt.
        // encode("motdepasse123") -> "$2a$10$N9qo8uLOickgx2ZMRZoMye..." (60 caractères)
        String hash = passwordEncoder.encode(password);
        User user = new User(email, hash, firstName, lastName, role);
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
