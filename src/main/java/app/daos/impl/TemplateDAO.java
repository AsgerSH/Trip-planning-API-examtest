package app.daos.impl;


import app.daos.IDAO;
import app.dtos.TemplateDTO;
import app.entities.Template;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.TypedQuery;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;

import java.util.List;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class TemplateDAO implements IDAO<TemplateDTO, Integer> {

    private static TemplateDAO instance;
    private static EntityManagerFactory emf;


    public static TemplateDAO getInstance(EntityManagerFactory _emf) {
        if (instance == null) {
            emf = _emf;
            instance = new TemplateDAO();
        }
        return instance;
    }

    @Override
    public TemplateDTO read(Integer integer) {
        try (EntityManager em = emf.createEntityManager()) {
            Template template = em.find(Template.class, integer);
            return new TemplateDTO(template);
        }
    }

    @Override
    public List<TemplateDTO> readAll() {
        try (EntityManager em = emf.createEntityManager()) {
            TypedQuery<TemplateDTO> query = em.createQuery("SELECT new app.dtos.TemplateDTO(t) FROM Template t", TemplateDTO.class);
            return query.getResultList();
        }
    }

    @Override
    public TemplateDTO create(TemplateDTO templateDTO) {
        try (EntityManager em = emf.createEntityManager()) {
            em.getTransaction().begin();

            Template t = templateDTO.toEntity();
            em.persist(t);
            em.getTransaction().commit();
            return new TemplateDTO(t);
        }
    }


    @Override
    public TemplateDTO update(Integer integer, TemplateDTO templateDTO) {
        try (EntityManager em = emf.createEntityManager()) {
            em.getTransaction().begin();
            Template t = em.find(Template.class, integer);
            if (t == null) throw new IllegalArgumentException("Template not found: " + integer);

            t.setTemplateName(templateDTO.getTemplateName());
            t.setTemplateType(templateDTO.getTemplateType());

            Template mergedTemplate = em.merge(t);
            em.getTransaction().commit();

            return new TemplateDTO(mergedTemplate);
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
            Template t = em.find(Template.class, integer);
            return t != null;
        }
    }


}
