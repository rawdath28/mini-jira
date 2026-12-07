package io.github.rawdath28.minijira.user;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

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
        // Règle métier : email unique
        if (userRepository.existsByEmail(email)) {
            throw new IllegalArgumentException("Cet email est déjà utilisé");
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
        return userRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Utilisateur introuvable : " + id));
    }
}