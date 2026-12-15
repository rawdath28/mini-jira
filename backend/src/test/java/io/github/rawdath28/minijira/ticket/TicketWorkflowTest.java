package io.github.rawdath28.minijira.ticket;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;

import io.github.rawdath28.minijira.common.ConflictException;
import io.github.rawdath28.minijira.project.Project;
import io.github.rawdath28.minijira.user.Role;
import io.github.rawdath28.minijira.user.User;

/**
 * Test UNITAIRE du workflow : pas de Spring, pas de base de données.
 * Il s'exécute en quelques millisecondes et vérifie la règle métier la plus
 * importante du projet.
 *
 * Lancer uniquement ce test : .\mvnw.cmd test -Dtest=TicketWorkflowTest
 */
class TicketWorkflowTest {

    private Ticket newTicket() {
        User owner = new User("owner@test.com", "hash", "Owner", "Test", Role.MANAGER);
        Project project = new Project("MJ", "Mini Jira", null, owner);
        return new Ticket(project, 1, TicketType.TASK, "Une tâche", null, Priority.MEDIUM, owner);
    }

    @Test
    void un_nouveau_ticket_commence_en_TODO() {
        assertThat(newTicket().getStatus()).isEqualTo(TicketStatus.TODO);
    }

    @Test
    void le_chemin_normal_va_de_TODO_a_DONE() {
        Ticket ticket = newTicket();

        ticket.changeStatus(TicketStatus.IN_PROGRESS);
        ticket.changeStatus(TicketStatus.IN_REVIEW);
        ticket.changeStatus(TicketStatus.DONE);

        assertThat(ticket.getStatus()).isEqualTo(TicketStatus.DONE);
    }

    @Test
    void on_ne_peut_pas_sauter_la_revue() {
        Ticket ticket = newTicket();

        assertThatThrownBy(() -> ticket.changeStatus(TicketStatus.DONE))
                .isInstanceOf(ConflictException.class)
                .hasMessageContaining("TODO -> DONE");
        assertThat(ticket.getStatus()).isEqualTo(TicketStatus.TODO);
    }

    @Test
    void une_revue_refusee_renvoie_en_cours() {
        Ticket ticket = newTicket();
        ticket.changeStatus(TicketStatus.IN_PROGRESS);
        ticket.changeStatus(TicketStatus.IN_REVIEW);

        ticket.changeStatus(TicketStatus.IN_PROGRESS);

        assertThat(ticket.getStatus()).isEqualTo(TicketStatus.IN_PROGRESS);
    }

    @Test
    void un_ticket_termine_peut_etre_rouvert_mais_pas_remis_a_faire() {
        Ticket ticket = newTicket();
        ticket.changeStatus(TicketStatus.IN_PROGRESS);
        ticket.changeStatus(TicketStatus.IN_REVIEW);
        ticket.changeStatus(TicketStatus.DONE);

        assertThatThrownBy(() -> ticket.changeStatus(TicketStatus.TODO))
                .isInstanceOf(ConflictException.class);

        ticket.changeStatus(TicketStatus.IN_PROGRESS);
        assertThat(ticket.getStatus()).isEqualTo(TicketStatus.IN_PROGRESS);
    }

    @Test
    void la_cle_du_ticket_combine_projet_et_numero() {
        assertThat(newTicket().getKey()).isEqualTo("MJ-1");
    }
}
