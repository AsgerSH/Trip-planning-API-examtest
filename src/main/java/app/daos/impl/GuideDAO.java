package app.daos.impl;

import app.daos.IDAO;
import app.dtos.GuideDTO;
import app.entities.Guide;
import app.entities.Trip;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.TypedQuery;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;

import java.util.List;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class GuideDAO implements IDAO<GuideDTO, Integer> {
    private static GuideDAO instance;
    private static EntityManagerFactory emf;

    public static GuideDAO getInstance(EntityManagerFactory _emf) {
        if (instance == null) {
            emf = _emf;
            instance = new GuideDAO();
        }
        return instance;
    }

    @Override
    public GuideDTO read(Integer id) {
        try (EntityManager em = emf.createEntityManager()) {
            Guide g = em.find(Guide.class, id);
            return g == null ? null : new GuideDTO(g);
        }
    }

    @Override
    public List<GuideDTO> readAll() {
        try (EntityManager em = emf.createEntityManager()) {
            TypedQuery<Guide> q = em.createQuery("SELECT g FROM Guide g", Guide.class);
            List<Guide> guides = q.getResultList();
            return GuideDTO.toDTOList(guides);
        }
    }

    @Override
    public GuideDTO create(GuideDTO dto) {
        try (EntityManager em = emf.createEntityManager()) {
            em.getTransaction().begin();
            Guide entity = dto.toEntity();
            em.persist(entity);
            em.getTransaction().commit();
            return new GuideDTO(entity);
        }
    }

    @Override
    public GuideDTO update(Integer id, GuideDTO dto) {
        try (EntityManager em = emf.createEntityManager()) {
            em.getTransaction().begin();
            Guide existing = em.find(Guide.class, id);
            if (existing == null) {
                em.getTransaction().rollback();
                return null;
            }
            Guide updated = dto.toEntity();
            existing.setName(updated.getName());
            existing.setEmail(updated.getEmail());
            existing.setPhone(updated.getPhone());
            existing.setYearsOfExperience(updated.getYearsOfExperience());

            em.merge(existing);
            em.getTransaction().commit();
            return new GuideDTO(existing);
        }
    }

    @Override
    public void delete(Integer id) {
        try (EntityManager em = emf.createEntityManager()) {
            em.getTransaction().begin();
            Guide g = em.find(Guide.class, id);
            if (g != null) {
                for (Trip t : g.getTrips()) {
                    t.getGuides().remove(g);
                }
                g.getTrips().clear();
                em.remove(g);
            }
            em.getTransaction().commit();
        }
    }

    @Override
    public boolean validatePrimaryKey(Integer id) {
        try (EntityManager em = emf.createEntityManager()) {
            return em.find(Guide.class, id) != null;
        }
    }
}
