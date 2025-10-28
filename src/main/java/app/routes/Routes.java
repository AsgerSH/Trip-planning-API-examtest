package app.routes;

import app.routes.impl.GuideRoutes;
import app.routes.impl.TripRoutes;
import io.javalin.apibuilder.EndpointGroup;

import static io.javalin.apibuilder.ApiBuilder.*;

public class Routes {

    private final TripRoutes tripRoutes = new TripRoutes();
    private final GuideRoutes guideRoutes = new GuideRoutes();

    public EndpointGroup getRoutes() {
        return () -> {
            path("/trips", tripRoutes.getRoutes());
            path("/guides", guideRoutes.getRoutes());
        };
    }
}
