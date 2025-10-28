package app.routes.impl;

import app.controllers.impl.TemplateController;
import app.security.enums.Role;
import io.javalin.apibuilder.EndpointGroup;

import static io.javalin.apibuilder.ApiBuilder.*;

public class TemplateRoutes {

    private final TemplateController templateController = new TemplateController();

    public EndpointGroup getRoutes(){
        return () -> {
            // Post
            post("/", templateController::create, Role.ADMIN);

            // Get
            get("/", templateController::readAll);
            get("/{id}", templateController::read);

            // Put
            put("/{id}", templateController::update, Role.ADMIN);

            // Delete
            delete("/{id}", templateController::delete, Role.ADMIN);

        };
    }
}
