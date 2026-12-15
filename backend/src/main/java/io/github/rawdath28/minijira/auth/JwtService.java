package io.github.rawdath28.minijira.auth;

import java.time.Duration;
import java.time.Instant;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;

import io.github.rawdath28.minijira.user.User;

/**
 * Fabrique les tokens JWT.
 *
 * <p>Un JWT est composé de 3 parties en Base64, séparées par des points :
 * {@code header.payload.signature}. Le payload est LISIBLE par tout le monde
 * (colle un token sur jwt.io pour voir) : on n'y met donc jamais de secret,
 * seulement des infos d'identification. La signature, elle, garantit que
 * personne ne l'a modifié.</p>
 */
@Service
public class JwtService {

    private final JwtEncoder jwtEncoder;
    private final Duration expiration;

    public JwtService(JwtEncoder jwtEncoder, @Value("${app.jwt.expiration}") Duration expiration) {
        this.jwtEncoder = jwtEncoder;
        this.expiration = expiration;
    }

    public String generateToken(User user) {
        Instant now = Instant.now();
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer("mini-jira")
                .issuedAt(now)
                .expiresAt(now.plus(expiration))
                .subject(String.valueOf(user.getId())) // "sub" = qui est l'utilisateur
                .claim("email", user.getEmail())
                .claim("role", user.getRole().name())  // lu par SecurityConfig pour hasRole()
                .build();

        JwsHeader header = JwsHeader.with(MacAlgorithm.HS256).build();
        return jwtEncoder.encode(JwtEncoderParameters.from(header, claims)).getTokenValue();
    }

    public long getExpirationSeconds() {
        return expiration.toSeconds();
    }
}
