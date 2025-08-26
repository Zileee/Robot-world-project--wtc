package za.co.wethinkcode.toyworld.acceptanceTest;
import kong.unirest.HttpResponse;
import kong.unirest.JsonNode;
import kong.unirest.Unirest;
import kong.unirest.json.JSONArray;
import kong.unirest.json.JSONObject;
import org.junit.jupiter.api.*;
import za.co.wethinkcode.toyworld.api.Server;
import za.co.wethinkcode.toyworld.api.WorldApi;
import za.co.wethinkcode.toyworld.api.WorldController;
import za.co.wethinkcode.toyworld.orm.WorldDAO;

import java.sql.SQLException;

import static org.junit.jupiter.api.Assertions.*;

/**
 *As a player I want to look around the world and
 * see my surroundings any obstruction at a
 * maximum distance specified by the world.
 */
@TestInstance(TestInstance.Lifecycle.PER_CLASS)

public class LookRobotTests {

    @Test
    void emptyWorld() throws InterruptedException, SQLException {
        Thread.sleep(3000);
        WorldApi api = new WorldApi(new WorldController(new Server(2, "none"), new WorldDAO()), 5000);
        api.start();
        // passing the server arguments = port,size, objects
        // Given that I am connected to a running Robot Worlds server

        // When I have successfully launched my robot to the world.
        LaunchArobot("hal");

        //Then I send a valid look request to the server.
        HttpResponse<JsonNode> look = responseServer("hal");


        // Then I should get a valid response from the server the result status code must be 200 OK.
        // and the content-type is application/json
        assertEquals(200, look.getStatus());
        assertEquals("application/json", look.getHeaders().getFirst("Content-Type"));
        assertNotNull(look.getBody());
        api.stop();
    }

    @Test
    void seeAndObstacle() throws InterruptedException, SQLException {
        Thread.sleep(3000);
        WorldApi api = new WorldApi(new WorldController(new Server(2, "none"), new WorldDAO()), 5000);
        api.start();
        // passing the server arguments = port,size, objects
        //Given a world of size 2x2
        // and the world has an obstacle at coordinate [0,1]


        //And I have successfully launched a robot into the world
        LaunchArobot("hal");


        //Then I send a valid look request to the server.
        HttpResponse<JsonNode> look = responseServer("hal");

        // I should get a valid response from the server the result status code 200 "OK".
        assertEquals(200, look.getStatus());
        assertEquals("application/json", look.getHeaders().getFirst("Content-Type"));

        //Then I should get a response back with an object of type OBSTACLE at a distance of 1 step.
        JSONObject Object = look.getBody().getObject();
        JSONArray objectList = (JSONArray) Object.getJSONObject("data").get("objects");
        for (int i = 0; i < objectList.length(); i++) {
            JSONObject currentObject = objectList.getJSONObject(i);
            assertEquals(1,currentObject.get("distance"));
        }
        api.stop();
    }

    @Test
    void seeRobotsAndObstacles() throws InterruptedException, SQLException {
        Thread.sleep(3000);
        WorldApi api = new WorldApi(new WorldController(new Server(2, "none"), new WorldDAO()), 5000);
        api.start();
        // passing the server arguments = port,size, objects
        //Given a world of size 2x2

        // and the world has an obstacle at coordinate [0,1]

        for (String name : new String[] {"HAL", "JOHN", "THEMBI", "SIHLE", "LUNGILE", "LULU", "MAX", "LUNA"}) {
            //and I have successfully launched 8 robots into the world
            LaunchArobot(name);
        }

        //When I ask the first robot to look
        HttpResponse<JsonNode> response = responseServer("HAL");


        // I should get a valid response from the server the result status code 200 "OK".
        assertEquals(200, response.getStatus());
        assertEquals("application/json", response.getHeaders().getFirst("Content-Type"));

        //Then I should get a response back
        // one object being an OBSTACLE that is one step away

        JSONObject Object = response.getBody().getObject();
        JSONArray objectList = (JSONArray) Object.getJSONObject("data").get("objects");


        int count = 0;
        for (int i = 0; i < objectList.length(); i++) {

            JSONObject currentObject = objectList.getJSONObject(i);

            //and three objects should be ROBOTs that is one step away
            if (currentObject.get("type").equals("ROBOT")){
                assertEquals(1,currentObject.get("distance"));
                count++;
            }else if(currentObject.get("type").equals("OBSTACLE")){
                assertEquals(1,currentObject.get("distance"));
            }
        }
        api.stop();

    }

    @Test
    void ObjectInView() throws InterruptedException, SQLException {
        Thread.sleep(3000);
        WorldApi api = new WorldApi(new WorldController(new Server(2, "none"), new WorldDAO()), 5000);
        api.start();
        // Given that I am connected to a running Robot Worlds server
        //and the world size and Visibility is configurable(size 1x1).


        LaunchArobot("hal");
        //Then I send a look request to the server.
        HttpResponse<JsonNode> response = responseServer("hal");

        // Then I should get a valid response from the server the result should be "OK".
        assertEquals(200, response.getStatus());
        assertEquals("application/json", response.getHeaders().getFirst("Content-Type"));


        //and show the list of Objects with the distance from the position I am.type and direction.

        JSONObject Object = response.getBody().getObject();


        JSONArray objectList = (JSONArray) Object.getJSONObject("data").get("objects");

        for (int i = 0; i < objectList.length(); i++) {
            JSONObject currentObject = objectList.getJSONObject(i);

            assertEquals("1",currentObject.get("distance").toString());


        }
        api.stop();

    }


    @Test
    void RobotInView() throws InterruptedException, SQLException {
        Thread.sleep(3000);
        WorldApi api = new WorldApi(new WorldController(new Server(2, "none"), new WorldDAO()), 5000);
        api.start();
        // Given that I am connected to a running Robot Worlds server
        //and the world size and Visibility is configurable(size 1x1).

        LaunchArobot("hal");
        //Then I send a look request to the server.
        HttpResponse<JsonNode> response = responseServer("hal");

        // Then I should get a valid response from the server the result should be "OK".
        assertEquals(200, response.getStatus());
        assertEquals("application/json", response.getHeaders().getFirst("Content-Type"));
        // check if the data and objects are not null
        assertNotNull(response.getBody());

        JSONObject Object = response.getBody().getObject();
        JSONArray objectList = (JSONArray) Object.getJSONObject("data").get("objects");

        for (int i = 0; i < objectList.length(); i++) {
            JSONObject currentObject = objectList.getJSONObject(i);
            if (!(currentObject.get("type").equals("ROBOT"))) {
                assertEquals(1, currentObject.get("distance"));

            }
        }
        api.stop();
    }

    public void LaunchArobot(String name) {

        //Launching robot called Hal to the world
        HttpResponse<JsonNode> response = Unirest.post("http://localhost:5000/robot/"+name)
                .header("Content-Type", "application/json")
                .body("{ \"command\": \"launch\",\"arguments\": [\"5\", \"5\"]}")
                .asJson();
    }

    public HttpResponse <JsonNode> responseServer(String name){

        return Unirest.post("http://localhost:5000/robot/"+ name)
                .header("Content-Type", "application/json")
                .body("{ \"command\": \"look\",\"arguments\": []}")
                .asJson();

    }
}
