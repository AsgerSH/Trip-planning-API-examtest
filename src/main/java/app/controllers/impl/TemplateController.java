package app.controllers.impl;

import app.config.HibernateConfig;
import app.controllers.IController;
import app.daos.impl.TemplateDAO;
import app.dtos.TemplateDTO;
import io.javalin.http.Context;
import jakarta.persistence.EntityManagerFactory;

import java.util.List;

public class TemplateController implements IController<TemplateDTO, Integer> {

    private final TemplateDAO dao;

    public TemplateController() {
        EntityManagerFactory emf = HibernateConfig.getEntityManagerFactory();
        this.dao = TemplateDAO.getInstance(emf);
    }

    @Override
    public void read(Context ctx) {
        // What we are requesting
        int id = ctx.pathParamAsClass("id", Integer.class).check(this::validatePrimaryKey, "Not a valid key").get();
        // The DTO
        TemplateDTO templateDTO = dao.read(id);
        // Response
        ctx.res().setStatus(200);
        ctx.json(templateDTO, TemplateDTO.class);
    }

    @Override
    public void readAll(Context ctx) {
        // List of DTOS
        List<TemplateDTO> templateDTOS = dao.readAll();
        // Response
        ctx.res().setStatus(200);
        ctx.json(templateDTOS, TemplateDTO.class);
    }

    @Override
    public void create(Context ctx) {
        // Request
        TemplateDTO jsonRequest = ctx.bodyAsClass(TemplateDTO.class);
        // DTO
        TemplateDTO templateDTO = dao.create(jsonRequest);
        // Response
        ctx.res().setStatus(201);
        ctx.json(templateDTO, TemplateDTO.class);
    }

    @Override
    public void update(Context ctx) {
        // Request
        int id = ctx.pathParamAsClass("id", Integer.class).check(this::validatePrimaryKey, "Not a valid id").get();
        // DTO
        TemplateDTO templateDTO = dao.update(id, validateEntity(ctx));
        // Response
        ctx.res().setStatus(200);
        ctx.json(templateDTO, TemplateDTO.class);
    }

    @Override
    public void delete(Context ctx) {
        // Request
        int id = ctx.pathParamAsClass("id", Integer.class).check(this::validatePrimaryKey, "Not a valid id").get();
        dao.delete(id);
        // Response
        ctx.res().setStatus(204);
    }

    @Override
    public boolean validatePrimaryKey(Integer integer) {
        return dao.validatePrimaryKey(integer);
    }

    @Override
    public TemplateDTO validateEntity(Context ctx) {
        return ctx.bodyValidator(TemplateDTO.class)
                .check(s -> s.getTemplateName() != null && !s.getTemplateName().isEmpty(), "Template name must be set")
                .check(s -> s.getTemplateType() != null, "TemplateType type must be set")
                .get();
    }
}
