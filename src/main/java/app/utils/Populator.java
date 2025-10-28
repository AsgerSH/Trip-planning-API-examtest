package app.utils;

import app.entities.Guide;
import app.entities.Trip;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.TypedQuery;

import java.time.OffsetDateTime;

public final class Populator {
    private Populator() {}

    public static void seed(EntityManagerFactory emf) {
        try (EntityManager em = emf.createEntityManager()) {
            if (existsData(em)) return;

            em.getTransaction().begin();

            // === Guides ===
            Guide g1 = new Guide();
            g1.setName("Alice Andersen");
            g1.setEmail("alice@example.com");
            g1.setPhone(12345678);
            g1.setYearsOfExperience(5);

            Guide g2 = new Guide();
            g2.setName("Bo Bjerre");
            g2.setEmail("bo@example.com");
            g2.setPhone(87654321);
            g2.setYearsOfExperience(8);

            em.persist(g1);
            em.persist(g2);

            // === Trips ===
            Trip t1 = new Trip();
            t1.setName("Beach Blast");
            t1.setStartTime(OffsetDateTime.now().plusDays(7));
            t1.setEndTime(OffsetDateTime.now().plusDays(10));
            t1.setLatitude(55.6761);
            t1.setLongitude(12.5683);
            t1.setCategory("Beach");
            t1.setPrice(5800.00);


            Trip t2 = new Trip();
            t2.setName("City Stroll");
            t2.setStartTime(OffsetDateTime.now().plusDays(14));
            t2.setEndTime(OffsetDateTime.now().plusDays(16));
            t2.setLatitude(56.1629);
            t2.setLongitude(10.2039);
            t2.setCategory("City");
            t2.setPrice(4800.00);


            // Link M:N begge veje
            link(t1, g1);
            link(t2, g1);
            link(t2, g2);

            em.persist(t1);
            em.persist(t2);

            em.getTransaction().commit();
        }
    }

    private static boolean existsData(EntityManager em) {
        long guides = count(em, "SELECT COUNT(g) FROM Guide g");
        long trips  = count(em, "SELECT COUNT(t) FROM Trip t");
        return guides > 0 || trips > 0;
    }

    private static long count(EntityManager em, String jpql) {
        TypedQuery<Long> q = em.createQuery(jpql, Long.class);
        return q.getSingleResult();
    }

    private static void link(Trip trip, Guide guide) {
        trip.getGuides().add(guide);
        guide.getTrips().add(trip);
    }
}
