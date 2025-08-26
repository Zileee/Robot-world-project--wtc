package za.co.wethinkcode.toyworld.acceptanceTest;

import kong.unirest.json.JSONObject;
import org.junit.jupiter.api.*;
import kong.unirest.HttpResponse;
import kong.unirest.JsonNode;
import kong.unirest.Unirest;
import za.co.wethinkcode.toyworld.api.*;
import za.co.wethinkcode.toyworld.orm.WorldDAO;

import java.sql.SQLException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
public class LaunchRobotTest {
    @Test
    public void shouldGetHelloWorld() throws SQLException, InterruptedException {
        Thread.sleep(2000);
        WorldApi api = new WorldApi(new WorldController(new Server(2, "none"), new WorldDAO()), 5000);
        api.start();
        HttpResponse<JsonNode> response = Unirest.post("http://localhost:5000/robot/HAL")
                .header("Content-Type", "application/json")
                .body("{ \"command\": \"launch\",\"arguments\": [\"5\"]}")
                .asJson();

        assertEquals(200, response.getStatus());

        HttpResponse<JsonNode> response1 = Unirest.post("http://localhost:5000/robot/R2D2")
                .header("Content-Type", "application/json")
                .body("{ \"command\": \"launch\",\"arguments\": [\"5\"]}")
                .asJson();

        assertEquals(200, response1.getStatus());
//        assertEquals("[0, 0]", response.getBody().getObject().getJSONObject("state").getString("position"));
        api.stop();
    }

    @Test
    public void shouldGet() throws SQLException, InterruptedException {
        Thread.sleep(2000);
        WorldApi api = new WorldApi(new WorldController(new Server(1, "none"), new WorldDAO()), 5000);
        api.start();
        HttpResponse<JsonNode> response = Unirest.post("http://localhost:5000/robot/HAL")
                .header("Content-Type", "application/json")
                .body("{ \"command\": \"launch\",\"arguments\": [\"5\"]}")
                .asJson();

        assertEquals(200, response.getStatus());
//        assertEquals("[0, 0]", response.getBody().getObject().getJSONObject("state").getString("position"));
        api.stop();
    }

    @Test
    public void validLaunchShouldSucceed() throws SQLException, InterruptedException {
        Thread.sleep(2000);
        WorldApi api = new WorldApi(new WorldController(new Server(1, "none"), new WorldDAO()), 5000);
        api.start();
        // When I send a valid launch request to the server
        HttpResponse<JsonNode> launch = Unirest.post("http://localhost:5000/robot/HAL")
                .header("Content-Type", "application/json")
                .body("{ \"command\": \"launch\",\"arguments\": [\"5\"]}")
                .asJson();

        // status code must be 200 OK and the content-type is application/json
        assertEquals(200, launch.getStatus());
        assertEquals("application/json", launch.getHeaders().getFirst("Content-Type"));

        //Then I should get a response with the state of the robot
        JSONObject jsonObject = launch.getBody().getObject();
        assertEquals(jsonObject.getJSONObject("state").get("position").toString(), "[0,0]");
        api.stop();
    }

    @Test
    public void invalidLaunchShouldFail() throws SQLException, InterruptedException {
        Thread.sleep(3000);
        WorldApi api = new WorldApi(new WorldController(new Server(1, "none"), new WorldDAO()), 5000);
        api.start();
        // When I send a valid launch request to the server
        HttpResponse<JsonNode> launch = Unirest.post("http://localhost:5000/robot/HAL")
                .header("Content-Type", "application/json")
                .body("{ \"command\": \"luanch\",\"arguments\": [\"5\"]}")
                .asJson();

        // status code must be 400 ERROR and the content-type is application/json
        assertEquals(400, launch.getStatus());
        assertEquals("application/json", launch.getHeaders().getFirst("Content-Type"));

        //Then I should get a response with the message "Unsupported command"
        JSONObject jsonObject = launch.getBody().getObject();
        assertEquals("Unsupported command", jsonObject.getJSONObject("data").get("message").toString());
        api.stop();
    }

    @Test
    public void noSpaceForAnotherRobot() throws SQLException, InterruptedException {
        Thread.sleep(3000);
        WorldApi api = new WorldApi(new WorldController(new Server(1, "none"), new WorldDAO()), 5000);
        api.start();
        // When I send a valid launch request to the server
        HttpResponse<JsonNode> launch = Unirest.post("http://localhost:5000/robot/HAL")
                .header("Content-Type", "application/json")
                .body("{ \"command\": \"launch\",\"arguments\": [\"5\"]}")
                .asJson();

        // status code must be 400 ERROR and the content-type is application/json
        assertEquals(200, launch.getStatus());
        assertEquals("application/json", launch.getHeaders().getFirst("Content-Type"));

        // When I send a valid command to launch another robot named "R2D2"
        HttpResponse<JsonNode> launch1 = Unirest.post("http://localhost:5000/robot/R2D2")
                .header("Content-Type", "application/json")
                .body("{ \"command\": \"launch\",\"arguments\": [\"5\"]}")
                .asJson();

        // status code must be 400 ERROR and the content-type is application/json
        assertEquals(409, launch1.getStatus());
        assertEquals("application/json", launch.getHeaders().getFirst("Content-Type"));

        //Then I should get a response with the message "No more space in this world"
        JSONObject jsonObject = launch1.getBody().getObject();
        assertEquals("No more space in this world", jsonObject.getJSONObject("data").get("message").toString());
        api.stop();
    }

    @Test
    public void robotWithSameName() throws SQLException, InterruptedException {
        Thread.sleep(3000);
        WorldApi api = new WorldApi(new WorldController(new Server(1, "none"), new WorldDAO()), 5000);
        api.start();
        // When I send a valid command to launch robot "HAL"
        HttpResponse<JsonNode> launch = Unirest.post("http://localhost:5000/robot/HAL")
                .header("Content-Type", "application/json")
                .body("{ \"command\": \"launch\",\"arguments\": [\"5\"]}")
                .asJson();

        // status code must be 200 OK and the content-type is application/json
        assertEquals(200, launch.getStatus());
        assertEquals("application/json", launch.getHeaders().getFirst("Content-Type"));

        // When I send a valid command to launch another robot named "HAL"
        HttpResponse<JsonNode> launch1 = Unirest.post("http://localhost:5000/robot/HAL")
                .header("Content-Type", "application/json")
                .body("{ \"command\": \"launch\",\"arguments\": [\"5\"]}")
                .asJson();

        // status code must be 400 ERROR and the content-type is application/json
        assertEquals(409, launch1.getStatus());
        assertEquals("application/json", launch.getHeaders().getFirst("Content-Type"));

        //Then I should get a response with the message "Too many of you in this world"
        JSONObject jsonObject = launch1.getBody().getObject();
        assertEquals("Too many of you in this world", jsonObject.getJSONObject("data").get("message").toString());
        api.stop();
    }

    @Test
    public void canLaunchAnotherRobot() throws SQLException, InterruptedException {
        Thread.sleep(3000);
        WorldApi api = new WorldApi(new WorldController(new Server(2, "none"), new WorldDAO()), 5000);
        api.start();
        // When I send a valid launch request to the server
        HttpResponse<JsonNode> launch = Unirest.post("http://localhost:5000/robot/HAL")
                .header("Content-Type", "application/json")
                .body("{ \"command\": \"launch\",\"arguments\": [\"5\"]}")
                .asJson();

        // status code must be 200 OK and the content-type is application/json
        assertEquals(200, launch.getStatus());
        assertEquals("application/json", launch.getHeaders().getFirst("Content-Type"));

        // When I send a valid command to launch another robot named "R2D2"
        HttpResponse<JsonNode> launch1 = Unirest.post("http://localhost:5000/robot/R2D2")
                .header("Content-Type", "application/json")
                .body("{ \"command\": \"launch\",\"arguments\": [\"5\"]}")
                .asJson();

        // status code must be 200 OK and the content-type is application/json
        assertEquals(200, launch1.getStatus());
        assertEquals("application/json", launch.getHeaders().getFirst("Content-Type"));
        api.stop();
    }

    @Test
    public void worldWithoutObstaclesIsFull() throws SQLException, InterruptedException {
        Thread.sleep(3000);
        WorldApi api = new WorldApi(new WorldController(new Server(2, "none"), new WorldDAO()), 5000);
        api.start();

        for (String name : new String[]{"HAL", "R2D2", "Sam", "Kai", "Jack", "Anna",
                "John", "Sia", "Matt"}) {
            HttpResponse<JsonNode> launch = Unirest.post("http://localhost:5000/robot/" + name)
                    .header("Content-Type", "application/json")
                    .body("{ \"command\": \"launch\",\"arguments\": [\"5\"]}")
                    .asJson();
            // status code must be 200 OK and the content-type is application/json
            assertEquals(200, launch.getStatus());
            assertEquals("application/json", launch.getHeaders().getFirst("Content-Type"));
        }

        // When I send a valid command to launch another robot named "R2D2"
        HttpResponse<JsonNode> launch1 = Unirest.post("http://localhost:5000/robot/Robert")
                .header("Content-Type", "application/json")
                .body("{ \"command\": \"launch\",\"arguments\": [\"5\"]}")
                .asJson();

        // status code must be 409 ERROR and the content-type is application/json
        assertEquals(409, launch1.getStatus());
        assertEquals("application/json", launch1.getHeaders().getFirst("Content-Type"));

        //Then I should get a response with the message "No more space in this world"
        JSONObject jsonObject = launch1.getBody().getObject();
        assertEquals("No more space in this world", jsonObject.getJSONObject("data").get("message").toString());
        api.stop();
    }

    @Test
    public void launchRobotInWorldWithObstacles() throws SQLException, InterruptedException {
        Thread.sleep(3000);
        WorldApi api = new WorldApi(new WorldController(new Server(2, "1,1"), new WorldDAO()), 5000);
        api.start();

        for (String name : new String[]{"HAL", "R2D2", "Sam", "Kai", "Jack", "Anna",
                "John", "Sia"}) {
            HttpResponse<JsonNode> launch = Unirest.post("http://localhost:5000/robot/" + name)
                    .header("Content-Type", "application/json")
                    .body("{ \"command\": \"launch\",\"arguments\": [\"5\"]}")
                    .asJson();
            // status code must be 200 OK and the content-type is application/json
            assertEquals(200, launch.getStatus());
            assertEquals("application/json", launch.getHeaders().getFirst("Content-Type"));

            JSONObject jsonObject = launch.getBody().getObject();
            assertNotEquals("[1,1]", jsonObject.getJSONObject("state").get("position").toString());
        }

        // When I send a valid command to launch another robot named "R2D2"
        HttpResponse<JsonNode> launch1 = Unirest.post("http://localhost:5000/robot/Robert")
                .header("Content-Type", "application/json")
                .body("{ \"command\": \"launch\",\"arguments\": [\"5\"]}")
                .asJson();

        // status code must be 409 ERROR and the content-type is application/json
        assertEquals(409, launch1.getStatus());
        assertEquals("application/json", launch1.getHeaders().getFirst("Content-Type"));

        //Then I should get a response with the message "No more space in this world"
        JSONObject jsonObject = launch1.getBody().getObject();
        assertEquals("No more space in this world", jsonObject.getJSONObject("data").get("message").toString());
        api.stop();
    }
}