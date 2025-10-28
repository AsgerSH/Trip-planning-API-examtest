package app.daos.impl;


import app.daos.IDAO;
import app.dtos.TripDTO;
import app.entities.Trip;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.TypedQuery;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;

import java.util.List;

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
    public TripDTO read(Integer integer) {
        try (EntityManager em = emf.createEntityManager()) {
            Trip trip = em.find(Trip.class, integer);
            return new TripDTO(trip);
        }
    }

    @Override
    public List<TripDTO> readAll() {
        try (EntityManager em = emf.createEntityManager()) {
            TypedQuery<TripDTO> query = em.createQuery("SELECT new app.dtos.TripDTO(t) FROM Trip t", TripDTO.class);
            return query.getResultList();
        }
    }

    @Override
    public TripDTO create(TripDTO tripDTO) {
        try (EntityManager em = emf.createEntityManager()) {
            em.getTransaction().begin();

            Trip t = tripDTO.toEntity();
            em.persist(t);
            em.getTransaction().commit();
            return new TripDTO(t);
        }
    }


    @Override
    public TripDTO update(Integer integer, TripDTO tripDTO) {
        try (EntityManager em = emf.createEntityManager()) {
            em.getTransaction().begin();
            Trip t = em.find(Trip.class, integer);
            if (t == null) throw new IllegalArgumentException("Trip not found: " + integer);

            t.setName(tripDTO.getTripName());
            t.setCategory(tripDTO.getCategory());

            Trip mergedTrip = em.merge(t);
            em.getTransaction().commit();

            return new TripDTO(mergedTrip);
        }
    }

    @Override
    public void delete(Integer id) {
        try (EntityManager em = emf.createEntityManager()) {
            em.getTransaction().begin();

            em.getTransaction().commit();
        }
    }

    @Override
    public boolean validatePrimaryKey(Integer integer) {
        try  (EntityManager em = emf.createEntityManager()) {
            Trip t = em.find(Trip.class, integer);
            return t != null;
        }
    }


}
