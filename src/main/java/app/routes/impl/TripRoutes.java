package app.routes.impl;

import app.controllers.impl.TripController;
import app.security.enums.Role;
import io.javalin.apibuilder.EndpointGroup;

import static io.javalin.apibuilder.ApiBuilder.*;

public class TripRoutes {

    private final TripController tripController = new TripController();

    public EndpointGroup getRoutes(){
        return () -> {
            // Create
            post("/", tripController::create, Role.ADMIN);

            // Read
            get("/", tripController::readAll, Role.ANYONE);
            get("/{id}", tripController::read, Role.ANYONE);

            get("/guides/totalprice", tripController::totalPricePerGuide, Role.ANYONE);

            get("/{id}/packing", tripController::packing, Role.ANYONE);
            get("/{id}/packing/weight", tripController::packingWeight, Role.ANYONE);


            // Update
            put("/{id}", tripController::update, Role.ADMIN);

            // Delete
            delete("/{id}", tripController::delete, Role.ADMIN);

            // Link existing guide to trip
            put("/{tripId}/guides/{guideId}", tripController::linkGuide, Role.ADMIN);
        };
    }
}
