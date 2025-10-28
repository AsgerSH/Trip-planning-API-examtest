package app.controllers.impl;

import app.config.HibernateConfig;
import app.controllers.IController;
import app.daos.impl.TripDAO;
import app.dtos.TripDTO;
import io.javalin.http.Context;
import jakarta.persistence.EntityManagerFactory;

import java.util.List;

public class TripController implements IController<TripDTO, Integer> {

    private final TripDAO dao;

    public TripController() {
        EntityManagerFactory emf = HibernateConfig.getEntityManagerFactory();
        this.dao = TripDAO.getInstance(emf);
    }

    @Override
    public void read(Context ctx) {
        // What we are requesting
        int id = ctx.pathParamAsClass("id", Integer.class).check(this::validatePrimaryKey, "Not a valid key").get();
        // The DTO
        TripDTO tripDTO = dao.read(id);
        // Response
        ctx.res().setStatus(200);
        ctx.json(tripDTO, TripDTO.class);
    }

    @Override
    public void readAll(Context ctx) {
        // List of DTOS
        List<TripDTO> tripDTOS = dao.readAll();
        // Response
        ctx.res().setStatus(200);
        ctx.json(tripDTOS, TripDTO.class);
    }

    @Override
    public void create(Context ctx) {
        // Request
        TripDTO jsonRequest = ctx.bodyAsClass(TripDTO.class);
        // DTO
        TripDTO tripDTO = dao.create(jsonRequest);
        // Response
        ctx.res().setStatus(201);
        ctx.json(tripDTO, TripDTO.class);
    }

    @Override
    public void update(Context ctx) {
        // Request
        int id = ctx.pathParamAsClass("id", Integer.class).check(this::validatePrimaryKey, "Not a valid id").get();
        // DTO
        TripDTO tripDTO = dao.update(id, validateEntity(ctx));
        // Response
        ctx.res().setStatus(200);
        ctx.json(tripDTO, TripDTO.class);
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
    public TripDTO validateEntity(Context ctx) {
        return ctx.bodyValidator(TripDTO.class)
                .check(s -> s.getTripName() != null && !s.getTripName().isEmpty(), "Trip name must be set")
                .check(s -> s.getCategory() != null, "TemplateType type must be set")
                .get();
    }
}
