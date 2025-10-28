package app.controllers.impl;

import app.config.HibernateConfig;
import app.controllers.IController;
import app.daos.impl.GuideDAO;
import app.dtos.GuideDTO;
import io.javalin.http.Context;
import jakarta.persistence.EntityManagerFactory;

import java.util.List;

public class GuideController implements IController<GuideDTO, Integer> {

    private final GuideDAO dao;

    public GuideController() {
        EntityManagerFactory emf = HibernateConfig.getEntityManagerFactory();
        this.dao = GuideDAO.getInstance(emf);
    }

    @Override
    public void read(Context ctx) {
        // What we are requesting
        int id = ctx.pathParamAsClass("id", Integer.class).check(this::validatePrimaryKey, "Not a valid key").get();
        // The DTO
        GuideDTO guideDTO = dao.read(id);
        // Response
        ctx.res().setStatus(200);
        ctx.json(guideDTO, GuideDTO.class);
    }

    @Override
    public void readAll(Context ctx) {
        // List of DTOS
        List<GuideDTO> guideDTOS = dao.readAll();
        // Response
        ctx.res().setStatus(200);
        ctx.json(guideDTOS, GuideDTO.class);
    }

    @Override
    public void create(Context ctx) {
        // Request
        GuideDTO jsonRequest = ctx.bodyAsClass(GuideDTO.class);
        // DTO
        GuideDTO guideDTO = dao.create(jsonRequest);
        // Response
        ctx.res().setStatus(201);
        ctx.json(guideDTO, GuideDTO.class);
    }

    @Override
    public void update(Context ctx) {
        // Request
        int id = ctx.pathParamAsClass("id", Integer.class).check(this::validatePrimaryKey, "Not a valid id").get();
        // DTO
        GuideDTO guideDTO = dao.update(id, validateEntity(ctx));
        // Response
        ctx.res().setStatus(200);
        ctx.json(guideDTO, GuideDTO.class);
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
    public GuideDTO validateEntity(Context ctx) {
        return ctx.bodyValidator(GuideDTO.class)
                .check(g -> g.getTemplateName() != null && !g.getTemplateName().isEmpty(), "Guide name must be set")
                .check(g -> g.getTemplateType() != null, "GuideType type must be set")
                .get();
    }
}
