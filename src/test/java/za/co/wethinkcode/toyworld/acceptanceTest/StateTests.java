// package za.co.wethinkcode.toyworld.acceptanceTest;

// import org.junit.jupiter.api.AfterEach;
// import org.junit.jupiter.api.BeforeEach;
// import org.junit.jupiter.api.Test;
// import za.co.wethinkcode.toyworld.client.ServerClient;
// import za.co.wethinkcode.toyworld.protocol.Request;
// import za.co.wethinkcode.toyworld.protocol.Response;

// import java.io.IOException;
// import java.util.ArrayList;

// import static org.junit.jupiter.api.Assertions.*;


// import org.junit.jupiter.api.AfterEach;
// import org.junit.jupiter.api.Test;
// import static org.junit.jupiter.api.Assertions.*;
// import za.co.wethinkcode.toyworld.client.ServerClient;
// import za.co.wethinkcode.toyworld.protocol.Request;
// import za.co.wethinkcode.toyworld.protocol.Response;

// import java.io.IOException;
// import java.util.List;

// public class StateTests {
//     ServerClient client = new ServerClient();
//     Process server;

//     @AfterEach
//     void disconnectFromServer() throws IOException {
//         client.disconnect();
//         server.destroyForcibly();
//     }

//     @Test
//     void stateForValidRobot() throws IOException {
//         server = serverProcess(5000, 1, "none");
//         client.connect();
//         // Given that I am connected to a running Robot Worlds server
//         // And the world is of size 1x1 (The world is configured or hardcoded to this size)
//         assertTrue(client.isConnected());

//         // And I've launched a robot named "HAL" into the world
//         assertEquals(Response.Result.OK, client.sendRequest(Request.create(
//                 "HAL", "launch shooter 5 5")).getResult());

//         // When I send a valid state request to the server
//         Response response = client.sendRequest(Request.fromJSON("{" +
//                 "  \"robot\": \"HAL\"," +
//                 "  \"command\": \"state\"," +
//                 "  \"arguments\": []" +
//                 "}"));

//         // Then I should get a valid response from the server
//         assertEquals(Response.Result.OK, response.getResult());

//         assertNotNull(response.getState());
//         assertNotNull(response.getState().get("position"));
//         assertNotNull(response.getState().get("direction"));

//         assertEquals(List.of(0, 0), response.getState().get("position"));
//         assertEquals("NORTH", response.getState().get("direction"));
//     }

//     @Test
//     void invalidResponseShouldFail() throws IOException {
//         server = serverProcess(5000, 1, "none");
//         client.connect();
//         // Given that I am connected to a running Robot Worlds server
//         // And the world is of size 1x1 (The world is configured or hardcoded to this size)
//         assertTrue(client.isConnected());

//         // When I send a valid state request to the server
//         Response response = client.sendRequest(Request.fromJSON("{" +
//                 "  \"robot\": \"HAL\"," +
//                 "  \"command\": \"state\"," +
//                 "  \"arguments\": []" +
//                 "}"));

//         // Then I should get an error response
//         assertEquals(Response.Result.ERROR, response.getResult());

//         // And the message "Robot does not exist"
//         assertNotNull(response.getData().get("message"));
//         assertEquals("Robot does not exist", response.getData().get("message"));
//     }

//     private Process serverProcess(int port, int size, String obstacles) {
//         try {
//             ProcessBuilder ps = new ProcessBuilder(
//                     "java", "-jar", "libs/reference-server-0.2.3.jar", "-p",
//                     String.valueOf(port), "-s", String.valueOf(size), "-o", obstacles);
//             Process process = ps.start();
//             Thread.sleep(3000);  // wait 3 seconds for the server program to start
//             return process;
//         } catch (IOException | InterruptedException exception) {
//             return null;
//         }
//     }
// }

