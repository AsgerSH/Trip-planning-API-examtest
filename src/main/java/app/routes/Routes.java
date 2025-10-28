package app.routes;

import app.routes.impl.TemplateRoutes;
import io.javalin.apibuilder.EndpointGroup;

import static io.javalin.apibuilder.ApiBuilder.get;
import static io.javalin.apibuilder.ApiBuilder.path;

public class Routes {

    private final TemplateRoutes templateRoutes = new TemplateRoutes();
//    private final ArtistRoutes artistRoutes = new ArtistRoutes();
//    private final PlaylistRoutes playlistRoutes = new PlaylistRoutes();

    public EndpointGroup getRoutes() {
        return () -> {
            path("/templates", templateRoutes.getRoutes());
//            path("/artists", artistRoutes.getRoutes());
//            path("/playlists", playlistRoutes.getRoutes());
        };
    }
}
