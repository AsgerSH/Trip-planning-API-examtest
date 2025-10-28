package app.routes.impl;

import app.controllers.impl.GuideController;
import app.security.enums.Role;
import io.javalin.apibuilder.EndpointGroup;

import static io.javalin.apibuilder.ApiBuilder.*;

public class GuideRoutes {

    private final GuideController guideController = new GuideController();

    public EndpointGroup getRoutes(){
        return () -> {
            // Post
            post("/", guideController::create, Role.ADMIN);

            // Get
            get("/", guideController::readAll);
            get("/{id}", guideController::read);

            // Put
            put("/{id}", guideController::update, Role.ADMIN);

            // Delete
            delete("/{id}", guideController::delete, Role.ADMIN);

        };
    }
}
