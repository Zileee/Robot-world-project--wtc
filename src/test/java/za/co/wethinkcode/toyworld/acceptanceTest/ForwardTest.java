package za.co.wethinkcode.toyworld.acceptanceTest;

import kong.unirest.json.JSONObject;
import org.junit.jupiter.api.*;
import kong.unirest.HttpResponse;
import kong.unirest.JsonNode;
import kong.unirest.Unirest;
import za.co.wethinkcode.toyworld.api.Server;
import za.co.wethinkcode.toyworld.api.WorldApi;
import za.co.wethinkcode.toyworld.api.WorldController;
import za.co.wethinkcode.toyworld.orm.WorldDAO;

import java.sql.SQLException;

import static org.junit.jupiter.api.Assertions.assertEquals;


@TestInstance(TestInstance.Lifecycle.PER_CLASS)
public class ForwardTest {
    @Test
    public void TestEmptyWorld() throws SQLException, InterruptedException {
        Thread.sleep(3000);
        WorldApi api = new WorldApi(new WorldController(new Server(1, "none"), new WorldDAO()), 5000);
        api.start();
        LaunchArobot();
        HttpResponse<JsonNode> forward = Unirest.post("http://localhost:5000/robot/hal")
                .header("Content-Type", "application/json")
                .body("{ \"command\": \"forward\",\"arguments\": [\"5\"]}")
                .asJson();

        // status code must be 200 OK and the content-type is application/json
        assertEquals(200, forward.getStatus());
        //
        assertEquals("application/json", forward.getHeaders().getFirst("Content-Type"));



        //Then I should get a  response with the message "At the NORTH edge"
        JSONObject jsonObject = forward.getBody().getObject();
        assertEquals("At the NORTH edge",jsonObject.getJSONObject("data").get("message"));

        //and the position information returned should be at co-ordinates [0,0]
        assertEquals("[0,0]", jsonObject.getJSONObject("state").get("position").toString());
        api.stop();
    }

    public void LaunchArobot(){
        //Launching robot called Hal to the world
        HttpResponse<JsonNode> response = Unirest.post("http://localhost:5000/robot/hal")
                .header("Content-Type", "application/json")
                .body("{ \"command\": \"launch\",\"arguments\": [\"5\", \"5\"]}")
                .asJson();

    }
}

