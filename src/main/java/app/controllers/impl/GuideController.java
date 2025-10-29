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
        // Request
        int id = ctx.pathParamAsClass("id", Integer.class).check(this::validatePrimaryKey, "Not a valid key").get();
        // DTO
        GuideDTO guideDTO = dao.read(id);
        if (guideDTO == null) {
            ctx.status(404);
            return;
        }
        // Response
        ctx.res().setStatus(200);
        ctx.json(guideDTO, GuideDTO.class);
    }

    @Override
    public void readAll(Context ctx) {
        List<GuideDTO> guideDTOS = dao.readAll();
        ctx.res().setStatus(200);
        ctx.json(guideDTOS, GuideDTO.class);
    }

    @Override
    public void create(Context ctx) {
        GuideDTO jsonRequest = ctx.bodyAsClass(GuideDTO.class);
        GuideDTO guideDTO = dao.create(jsonRequest);
        ctx.res().setStatus(201);
        ctx.json(guideDTO, GuideDTO.class);
    }

    @Override
    public void update(Context ctx) {
        int id = ctx.pathParamAsClass("id", Integer.class).check(this::validatePrimaryKey, "Not a valid id").get();
        GuideDTO guideDTO = dao.update(id, validateEntity(ctx));
        if (guideDTO == null) {
            ctx.status(404);
            return;
        }
        ctx.res().setStatus(200);
        ctx.json(guideDTO, GuideDTO.class);
    }

    @Override
    public void delete(Context ctx) {
        int id = ctx.pathParamAsClass("id", Integer.class).check(this::validatePrimaryKey, "Not a valid id").get();
        dao.delete(id);
        ctx.res().setStatus(204);
    }

    @Override
    public boolean validatePrimaryKey(Integer integer) {
        return dao.validatePrimaryKey(integer);
    }

    @Override
    public GuideDTO validateEntity(Context ctx) {
        return ctx.bodyValidator(GuideDTO.class)
                .check(g -> g.getName() != null && !g.getName().isBlank(), "Guide name must be set")
                .check(g -> g.getEmail() != null && !g.getEmail().isBlank(), "Email must be set")
                .check(g -> g.getEmail().contains("@"), "Email must be valid")
                .check(g -> g.getPhone() != null && g.getPhone() > 0, "Phone must be > 0")
                .check(g -> g.getYearsOfExperience() != null && g.getYearsOfExperience() >= 0, "Years of experience must be >= 0")
                .get();
    }


}
