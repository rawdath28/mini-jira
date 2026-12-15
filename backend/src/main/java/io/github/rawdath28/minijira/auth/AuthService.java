package io.github.rawdath28.minijira.auth;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import io.github.rawdath28.minijira.common.UnauthorizedException;
import io.github.rawdath28.minijira.user.Role;
import io.github.rawdath28.minijira.user.User;
import io.github.rawdath28.minijira.user.UserRepository;
import io.github.rawdath28.minijira.user.UserResponse;
import io.github.rawdath28.minijira.user.UserService;

@Service
public class AuthService {

    private final UserService userService;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(UserService userService, UserRepository userRepository,
                       PasswordEncoder passwordEncoder, JwtService jwtService) {
        this.userService = userService;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    /** Inscription : crée un MEMBER, puis le connecte directement. */
    @Transactional
    public AuthResponse register(RegisterRequest request) {
        User user = userService.create(
                request.email(), request.password(),
                request.firstName(), request.lastName(),
                Role.MEMBER);
        return toAuthResponse(user);
    }

    /** Connexion : vérifie email + mot de passe, puis renvoie un token. */
    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest request) {
        User user = userRepository.findByEmail(request.email())
                .filter(u -> passwordEncoder.matches(request.password(), u.getPassword()))
                // Même message que l'email existe ou non : on ne révèle pas
                // à un attaquant quels emails ont un compte.
                .orElseThrow(() -> new UnauthorizedException("Email ou mot de passe incorrect"));
        return toAuthResponse(user);
    }

    private AuthResponse toAuthResponse(User user) {
        String token = jwtService.generateToken(user);
        return new AuthResponse(token, "Bearer", jwtService.getExpirationSeconds(), UserResponse.from(user));
    }
}
