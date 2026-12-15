package io.github.rawdath28.minijira.auth;

import java.nio.charset.StandardCharsets;
import java.util.List;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.oauth2.server.resource.authentication.JwtGrantedAuthoritiesConverter;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import com.nimbusds.jose.jwk.source.ImmutableSecret;

/**
 * Configuration de la sécurité de l'API.
 *
 * <p>Principe de l'authentification par JWT (JSON Web Token) :</p>
 * <ol>
 *   <li>Le client envoie email + mot de passe à {@code POST /api/auth/login}.</li>
 *   <li>Si c'est bon, le serveur renvoie un <b>token signé</b> qui contient
 *       l'id, l'email et le rôle de l'utilisateur, et une date d'expiration.</li>
 *   <li>Ensuite, le client envoie ce token à chaque requête, dans l'en-tête
 *       {@code Authorization: Bearer <token>}.</li>
 *   <li>Le serveur vérifie la signature : si personne ne l'a modifié et qu'il
 *       n'est pas expiré, il sait qui fait la requête. Pas besoin de session
 *       en mémoire : on dit que l'API est <b>stateless</b>.</li>
 * </ol>
 *
 * <p>On utilise le support JWT intégré à Spring Security (module
 * "OAuth2 Resource Server") plutôt qu'une librairie externe : moins de code
 * maison, donc moins de failles possibles.</p>
 */
@Configuration
public class SecurityConfig {

    /**
     * Les règles d'accès. Spring les lit dans l'ordre : la première qui
     * correspond à la requête s'applique.
     */
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            // CSRF protège les applis qui utilisent des cookies de session.
            // Notre API utilise un token dans un en-tête : CSRF ne s'applique pas.
            .csrf(csrf -> csrf.disable())
            // Autorise le front Angular (autre port) à appeler l'API
            .cors(cors -> {})
            // Pas de session côté serveur : chaque requête porte son token
            .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authorizeHttpRequests(auth -> auth
                // Public : inscription, connexion, et l'état de santé de l'appli
                .requestMatchers(HttpMethod.POST, "/api/auth/register", "/api/auth/login").permitAll()
                .requestMatchers("/actuator/health").permitAll()
                // "/error" : page interne où Spring renvoie les erreurs (400, 500...).
                // Si elle est protégée, toute erreur se transforme en 401 trompeur.
                .requestMatchers("/error").permitAll()
                // Documentation Swagger : publique (elle ne contient aucune donnée)
                .requestMatchers("/swagger-ui.html", "/swagger-ui/**", "/v3/api-docs/**").permitAll()
                // Seul un ADMIN peut créer un utilisateur en choisissant son rôle
                .requestMatchers(HttpMethod.POST, "/api/users").hasRole("ADMIN")
                // Tout le reste demande d'être connecté
                .anyRequest().authenticated())
            // "Ce serveur accepte des tokens JWT" : Spring vérifie lui-même
            // la signature et l'expiration de chaque token reçu.
            .oauth2ResourceServer(oauth2 -> oauth2
                .jwt(jwt -> jwt.jwtAuthenticationConverter(jwtAuthenticationConverter())));
        return http.build();
    }

    /**
     * Transforme le claim "role" du token (ex. "ADMIN") en autorité Spring
     * "ROLE_ADMIN", ce qui fait marcher {@code hasRole("ADMIN")} ci-dessus.
     */
    private JwtAuthenticationConverter jwtAuthenticationConverter() {
        JwtGrantedAuthoritiesConverter authorities = new JwtGrantedAuthoritiesConverter();
        authorities.setAuthoritiesClaimName("role");
        authorities.setAuthorityPrefix("ROLE_");

        JwtAuthenticationConverter converter = new JwtAuthenticationConverter();
        converter.setJwtGrantedAuthoritiesConverter(authorities);
        return converter;
    }

    /**
     * BCrypt : algorithme de hash fait pour les mots de passe. Il est
     * volontairement LENT et ajoute un "sel" aléatoire, donc deux mots de
     * passe identiques donnent deux hash différents.
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    /** Clé secrète partagée qui sert à signer ET à vérifier les tokens (HMAC-SHA256). */
    @Bean
    public SecretKey jwtSecretKey(@Value("${app.jwt.secret}") String secret) {
        byte[] bytes = secret.getBytes(StandardCharsets.UTF_8);
        if (bytes.length < 32) {
            throw new IllegalStateException("app.jwt.secret doit faire au moins 32 caractères");
        }
        return new SecretKeySpec(bytes, "HmacSHA256");
    }

    /** Fabrique (signe) les tokens. Utilisé par JwtService. */
    @Bean
    public JwtEncoder jwtEncoder(SecretKey jwtSecretKey) {
        return new NimbusJwtEncoder(new ImmutableSecret<>(jwtSecretKey));
    }

    /** Vérifie les tokens reçus. Utilisé automatiquement par Spring Security. */
    @Bean
    public JwtDecoder jwtDecoder(SecretKey jwtSecretKey) {
        return NimbusJwtDecoder.withSecretKey(jwtSecretKey)
                .macAlgorithm(MacAlgorithm.HS256)
                .build();
    }

    /** CORS : le navigateur n'autorise le front à appeler l'API que si l'API l'accepte. */
    @Bean
    public CorsConfigurationSource corsConfigurationSource(
            @Value("${app.cors.allowed-origin}") String allowedOrigin) {
        CorsConfiguration config = new CorsConfiguration();
        config.setAllowedOrigins(List.of(allowedOrigin));
        config.setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));
        config.setAllowedHeaders(List.of("Authorization", "Content-Type"));

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/api/**", config);
        return source;
    }
}
