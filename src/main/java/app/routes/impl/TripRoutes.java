package app.routes.impl;

import app.controllers.impl.TripController;
import app.security.enums.Role;
import io.javalin.apibuilder.EndpointGroup;

import static io.javalin.apibuilder.ApiBuilder.*;

public class TripRoutes {

    private final TripController tripController = new TripController();

    public EndpointGroup getRoutes(){
        return () -> {
            // Post
            post("/", tripController::create, Role.ANYONE);

            // Get
            get("/", tripController::readAll, Role.ANYONE);
            get("/{id}", tripController::read, Role.ANYONE);

            // Put
            put("/{id}", tripController::update, Role.ANYONE);

            // Delete
            delete("/{id}", tripController::delete, Role.ANYONE);

        };
    }
}
