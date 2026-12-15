package io.github.rawdath28.minijira.auth;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

import io.github.rawdath28.minijira.user.Role;
import io.github.rawdath28.minijira.user.UserRepository;
import io.github.rawdath28.minijira.user.UserService;

/**
 * Crée un compte ADMIN au démarrage s'il n'existe pas encore.
 *
 * <p>Problème de "la poule et l'œuf" : seul un ADMIN peut créer des
 * utilisateurs avec un rôle, mais au premier lancement il n'y a personne.
 * Ce composant règle ça. Email et mot de passe viennent de
 * application.properties (et de variables d'environnement en production).</p>
 *
 * <p>Un {@link ApplicationRunner} s'exécute une fois, juste après le démarrage.</p>
 */
@Component
public class AdminInitializer implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(AdminInitializer.class);

    private final UserRepository userRepository;
    private final UserService userService;
    private final String adminEmail;
    private final String adminPassword;

    public AdminInitializer(UserRepository userRepository, UserService userService,
                            @Value("${app.admin.email}") String adminEmail,
                            @Value("${app.admin.password}") String adminPassword) {
        this.userRepository = userRepository;
        this.userService = userService;
        this.adminEmail = adminEmail;
        this.adminPassword = adminPassword;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (userRepository.existsByEmail(adminEmail)) {
            return;
        }
        userService.create(adminEmail, adminPassword, "Admin", "Mini Jira", Role.ADMIN);
        log.info("Compte administrateur créé : {}", adminEmail);
    }
}
