package za.co.wethinkcode.toyworld.api;

import io.javalin.Javalin;
import io.javalin.openapi.plugin.OpenApiConfiguration;
import io.javalin.openapi.plugin.OpenApiPlugin;
import io.javalin.openapi.plugin.redoc.ReDocConfiguration;
import io.javalin.openapi.plugin.redoc.ReDocPlugin;
import io.javalin.openapi.plugin.swagger.SwaggerConfiguration;
import io.javalin.openapi.plugin.swagger.SwaggerPlugin;

import static io.javalin.apibuilder.ApiBuilder.*;

public class WorldApi {
    private WorldController controller;
    private Javalin server;
    private final int port;

    public WorldApi(WorldController controller, int port) {
        this.controller = controller;
        this.port = port;
        server = Javalin.create(config -> {
            OpenApiConfiguration openApiConfiguration = new OpenApiConfiguration();
            openApiConfiguration.getInfo().setTitle("Javalin OpenAPI example");
            config.plugins.register(new OpenApiPlugin(openApiConfiguration));
            config.plugins.register(new SwaggerPlugin(new SwaggerConfiguration()));
            config.plugins.register(new ReDocPlugin(new ReDocConfiguration()));
        });
        addRoute();
        System.out.printf("Check out ReDoc docs at http://localhost:%d/redoc%n", port);
    }

    public Javalin start() {
        return server.start(port);
    }

    public Javalin stop() {
        return server.stop();
    }
    private void addRoute() {
        server.routes(() -> {
            path("world", () -> {
                get(controller::getWorld);
                path("{world}", () -> {
                    get(controller::setWorld);
                });
            });
            path("robot", () -> {
                path("{name}", () -> {
                    post(controller::handleCommand);
                });
            });
        });
    }
}
