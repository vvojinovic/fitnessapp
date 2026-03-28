package org.acme.scheduler;

import java.time.LocalDateTime;

import io.quarkus.scheduler.Scheduled;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.transaction.Transactional;

@ApplicationScoped
public class MembershipCardScheduler {

    @Inject
    EntityManager em;

    @Scheduled(every = "10s")
    @Transactional
    public void deactivateExpiredCards() {
        int updated = em.createNativeQuery("""
                    UPDATE membership_card
                    SET active = false
                    WHERE active = true
                      AND end_date < CURRENT_DATE
                """).executeUpdate();

        System.out.println("SCHEDULER RADI | vrijeme: " + LocalDateTime.now() + " | azurirano kartica: " + updated);
    }
}