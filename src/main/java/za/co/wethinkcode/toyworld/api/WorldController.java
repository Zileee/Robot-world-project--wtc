package za.co.wethinkcode.toyworld.api;

import io.javalin.http.Context;
import io.javalin.http.HttpStatus;
import io.javalin.openapi.*;
import org.json.JSONObject;
import za.co.wethinkcode.toyworld.orm.WorldDAO;
import za.co.wethinkcode.toyworld.orm.WorldDO;
import za.co.wethinkcode.toyworld.protocol.Request;
import za.co.wethinkcode.toyworld.robotworld.Commands;
import za.co.wethinkcode.toyworld.world.IWorld;

import java.sql.SQLException;
import java.util.Optional;

public class WorldController {
    private final Server server;
    private final WorldDAO database;

    public WorldController(Server server, WorldDAO database) {
        this.server = server;
        this.database= database;
    }

    @OpenApi(
            summary = "Get all objects in the current world.",
            operationId = "getWorld",
            path = "/world",
            tags = {"World"},
            responses = {
                    @OpenApiResponse(status = "200")
            }
    )
    public void getWorld(Context context) {
        context.json(server.getWorld());
    }

    @OpenApi(
            summary = "Restore world from database and return all its objects.",
            operationId = "setWorld",
            path = "/world/{world}",
            tags = {"World"},
            responses = {
                    @OpenApiResponse(status = "200"),
                    @OpenApiResponse(status = "404",
                            description = "There is no world in the database with the provided name.")
            }
    )
    public void setWorld(Context context) throws SQLException {
        Optional<IWorld> world = database.getWorld(context.pathParam("world"));

        if (world.isPresent()) {
            server.setWorld(world.get());
            getWorld(context);
        } else {
            context.status(HttpStatus.NOT_FOUND);
        }

    }

    @OpenApi(
            summary = "Executes command provided in the request body.",
            operationId = "handleCommand",
            path = "/robot/{name}",
            tags = {"Robot"},
            responses = {
                    @OpenApiResponse(status = "200", content = {@OpenApiContent(from = WorldDO.class)}),
                    @OpenApiResponse(status = "400", description = "Unsupported Command."),
                    @OpenApiResponse(status = "409", description = "Execution Error.")
            }
    )
    public void handleCommand(Context context) {
        try {
            Request request = Request.fromJSON(new JSONObject(context.body()).put("robot", context.pathParam("name")).toString());
            JSONObject command = Commands.getCommandWith(request.getCommand()).execute(server, request.getRobot(), request.getArguments().toArray(new String[0]));

            context.json(command.toString());
        } catch (IWorld.WorldException | Server.RequestException exception) {
            context.status(HttpStatus.CONFLICT);
            context.json("{\"result\": \"ERROR\", \"data\": {\"message\": \"" + exception.getMessage() + "\"}}");
        } catch (Commands.UnknownRobotCommandException exception) {
            context.status(HttpStatus.BAD_REQUEST);
            context.json("{\"result\": \"ERROR\", \"data\": {\"message\": \"" + exception.getMessage() + "\"}}");
        }
    }
}
