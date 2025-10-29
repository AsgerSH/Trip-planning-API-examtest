package integration;
import app.security.utils.SecuritySeeder;
import io.javalin.Javalin;
import io.restassured.RestAssured;
import org.junit.jupiter.api.*;

import app.config.ApplicationConfig;
import app.config.HibernateConfig;
import app.utils.Populator;
import jakarta.persistence.EntityManagerFactory;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
public class BaseApiTest {
    protected Javalin app;

    @BeforeAll
    void boot() {
        // Ensure the app/controllers will also use TEST EMF
        HibernateConfig.setTest(true);

        // IMPORTANT: seed the SAME EMF that controllers will use
        EntityManagerFactory emf = HibernateConfig.getEntityManagerFactory();
        Populator.seed(emf);
        SecuritySeeder.seedDefaults(emf);

        // Start the server (ApplicationConfig already mounts /api)
        app = ApplicationConfig.startServer(0);

        // RestAssured config
        RestAssured.baseURI = "http://localhost";
        RestAssured.port = app.port();
        RestAssured.basePath = "/api";
    }

    @AfterAll
    void tearDown() {
        if (app != null) ApplicationConfig.stopServer(app);
    }
}
