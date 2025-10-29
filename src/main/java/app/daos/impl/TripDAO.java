package app.daos.impl;

import app.daos.IDAO;
import app.dtos.TripDTO;
import app.entities.Guide;
import app.entities.Trip;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.TypedQuery;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class TripDAO implements IDAO<TripDTO, Integer> {
    private static TripDAO instance;
    private static EntityManagerFactory emf;

    public static TripDAO getInstance(EntityManagerFactory _emf) {
        if (instance == null) {
            emf = _emf;
            instance = new TripDAO();
        }
        return instance;
    }

    @Override
    public TripDTO read(Integer id) {
        try (EntityManager em = emf.createEntityManager()) {
            Trip t = em.find(Trip.class, id);
            return t == null ? null : new TripDTO(t);
        }
    }

    @Override
    public List<TripDTO> readAll() {
        try (EntityManager em = emf.createEntityManager()) {
            TypedQuery<Trip> q = em.createQuery("SELECT t FROM Trip t", Trip.class);
            List<Trip> trips = q.getResultList();
            return TripDTO.toDTOList(trips);
        }
    }

    @Override
    public TripDTO create(TripDTO dto) {
        try (EntityManager em = emf.createEntityManager()) {
            em.getTransaction().begin();
            Trip entity = dto.toEntity();
            em.persist(entity);
            em.getTransaction().commit();
            return new TripDTO(entity);
        }
    }

    @Override
    public TripDTO update(Integer id, TripDTO dto) {
        try (EntityManager em = emf.createEntityManager()) {
            em.getTransaction().begin();
            Trip existing = em.find(Trip.class, id);
            if (existing == null) {
                em.getTransaction().rollback();
                return null;
            }

            Trip updated = dto.toEntity();
            existing.setName(updated.getName());
            existing.setStartTime(updated.getStartTime());
            existing.setEndTime(updated.getEndTime());
            existing.setLatitude(updated.getLatitude());
            existing.setLongitude(updated.getLongitude());
            existing.setPrice(updated.getPrice());
            existing.setCategory(updated.getCategory());

            em.merge(existing);
            em.getTransaction().commit();
            return new TripDTO(existing);
        }
    }

    @Override
    public void delete(Integer id) {
        try (EntityManager em = emf.createEntityManager()) {
            em.getTransaction().begin();
            Trip t = em.find(Trip.class, id);
            if (t != null) {
                // Unlink M:N for at undgå constraint-fejl
                for (Guide g : t.getGuides()) {
                    g.getTrips().remove(t);
                }
                t.getGuides().clear();
                em.remove(t);
            }
            em.getTransaction().commit();
        }
    }

    public void linkGuideToTrip(Integer tripId, Integer guideId) {
        try (EntityManager em = emf.createEntityManager()) {
            em.getTransaction().begin();

            Trip t = em.find(Trip.class, tripId);
            Guide g = em.find(Guide.class, guideId);
            if (t == null || g == null) {
                em.getTransaction().rollback();
                return;
            }

            // keep both sides in sync
            t.getGuides().add(g);
            g.getTrips().add(t);

            em.merge(t);
            em.getTransaction().commit();
        }
    }

    public List<TripDTO> readAllByCategory(String category) {
        try (var em = emf.createEntityManager()) {
            var q = em.createQuery("SELECT t FROM Trip t WHERE LOWER(t.category) = :c", app.entities.Trip.class);
            q.setParameter("c", category.toLowerCase());
            return TripDTO.toDTOList(q.getResultList());
        }
    }

    public List<Map<String, Object>> totalPricePerGuide() {
        try (var em = emf.createEntityManager()) {
            var q = em.createQuery(
                    "SELECT g.id, COALESCE(SUM(t.price), 0) " +
                            "FROM Guide g LEFT JOIN g.trips t " +
                            "GROUP BY g.id ORDER BY g.id",
                    Object[].class
            );
            List<Object[]> rows = q.getResultList();
            List<Map<String, Object>> out = new ArrayList<>(rows.size());
            for (Object[] r : rows) {
                Map<String, Object> m = new HashMap<>();
                m.put("guideId", r[0]);
                m.put("totalPrice", r[1]);
                out.add(m);
            }
            return out;
        }
    }



    @Override
    public boolean validatePrimaryKey(Integer id) {
        try (EntityManager em = emf.createEntityManager()) {
            return em.find(Trip.class, id) != null;
        }
    }
}
