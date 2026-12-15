package io.github.rawdath28.minijira;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import com.jayway.jsonpath.JsonPath;

/**
 * Test d'INTÉGRATION : toute l'application tourne (sécurité, controllers,
 * services, Flyway, vraie base PostgreSQL via Testcontainers). On envoie de
 * vraies requêtes HTTP simulées avec MockMvc, comme le ferait le front.
 *
 * Lancer : .\mvnw.cmd test   (Docker Desktop doit être lancé)
 */
@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
class ApiIntegrationTest {

    @Autowired
    private MockMvc mvc;

    private String adminToken;

    @BeforeEach
    void loginAsAdmin() throws Exception {
        adminToken = login("admin@minijira.dev", "Admin1234!");
    }

    @Test
    void sans_token_l_api_repond_401() throws Exception {
        mvc.perform(get("/api/projects"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void mauvais_mot_de_passe_repond_401() throws Exception {
        mvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email": "admin@minijira.dev", "password": "faux"}
                                """))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void parcours_complet_projet_ticket_workflow_commentaire() throws Exception {
        // Création d'un projet
        mvc.perform(post("/api/projects")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"key": "IT", "name": "Projet de test"}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.key").value("IT"));

        // Création d'un ticket : clé IT-1, statut TODO
        mvc.perform(post("/api/projects/IT/tickets")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"type": "BUG", "title": "Ça plante"}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.key").value("IT-1"))
                .andExpect(jsonPath("$.status").value("TODO"))
                .andExpect(jsonPath("$.priority").value("MEDIUM"));

        // Transition interdite : TODO -> DONE
        mvc.perform(patch("/api/tickets/IT-1/status")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"status": "DONE"}
                                """))
                .andExpect(status().isConflict());

        // Transition autorisée : TODO -> IN_PROGRESS
        mvc.perform(patch("/api/tickets/IT-1/status")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"status": "IN_PROGRESS"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("IN_PROGRESS"));

        // Commentaire
        mvc.perform(post("/api/tickets/IT-1/comments")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"content": "Je regarde ça"}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.ticketKey").value("IT-1"));

        mvc.perform(get("/api/tickets/IT-1/comments")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1));
    }

    @Test
    void un_non_membre_ne_voit_pas_le_projet() throws Exception {
        mvc.perform(post("/api/projects")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"key": "PRIV", "name": "Projet privé"}
                                """))
                .andExpect(status().isCreated());

        mvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email": "intrus@test.com", "password": "motdepasse123",
                                 "firstName": "In", "lastName": "Trus"}
                                """))
                .andExpect(status().isCreated());
        String intrusToken = login("intrus@test.com", "motdepasse123");

        mvc.perform(get("/api/projects/PRIV")
                        .header("Authorization", "Bearer " + intrusToken))
                .andExpect(status().isForbidden());

        // Un MEMBER ne peut pas créer de projet
        mvc.perform(post("/api/projects")
                        .header("Authorization", "Bearer " + intrusToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"key": "NOPE", "name": "Refusé"}
                                """))
                .andExpect(status().isForbidden());
    }

    private String login(String email, String password) throws Exception {
        String body = mvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\": \"" + email + "\", \"password\": \"" + password + "\"}"))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        return JsonPath.read(body, "$.token");
    }
}
