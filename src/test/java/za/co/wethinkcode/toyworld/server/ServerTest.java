//package za.co.wethinkcode.toyworld.server;
//
//import org.junit.jupiter.api.AfterEach;
//import org.junit.jupiter.api.BeforeEach;
//import org.junit.jupiter.api.Test;
//import za.co.wethinkcode.toyworld.client.ServerClient;
//import za.co.wethinkcode.toyworld.protocol.Request;
//import za.co.wethinkcode.toyworld.protocol.Response;
//
//import java.io.IOException;
//
//import static org.junit.jupiter.api.Assertions.*;
//
//
//class ServerTest {
//    private Process server;
//    private Thread serverThread;
//
//
//   @BeforeEach
//   void setUpServer() throws IOException {
//       server = serverProcess(5000, 4, "none");
//   }
//
//   @AfterEach
//   void closeServer() throws InterruptedException {
//       server.destroyForcibly();
//   }
//
//    @Test
//    void singleClientLaunchSingleRobot() throws IOException {
//        ServerClient client = new ServerClient();
//        client.connect();
//        Response response = client.sendRequest(Request.create("Bob","Launch"));
//        assertEquals(Response.Result.OK, response.getResult());
//
//        assertEquals("NORTH", response.getState().get("direction"));
//        assertEquals("NORMAL", response.getState().get("status"));
//    }
//
//    @Test
//    void singleClientCannotLaunch2RobotsWithSameName() throws IOException {
//        ServerClient client = new ServerClient();
//        client.connect();
//        Response response = client.sendRequest(Request.create("Bob", "Launch"));
//
//        assertEquals("NORTH", response.getState().get("direction"));
//        assertEquals("NORMAL", response.getState().get("status"));
//
//        response = client.sendRequest(Request.create("Bob", "Launch"));
//        assertEquals(Response.Result.ERROR, response.getResult());
//        assertEquals("Too many of you in this world", response.getData().get("message"));
//    }
//
//    @Test
//    void singleClientCanLaunchMultipleDifferentRobots() throws IOException {
//        ServerClient client = new ServerClient();
//        client.connect();
//        Response response = client.sendRequest(Request.create("Bob", "Launch"));
//
//        assertEquals("NORTH", response.getState().get("direction"));
//        assertEquals("NORMAL", response.getState().get("status"));
//
//        response = client.sendRequest(Request.create("Harold", "Launch"));
//        assertEquals(Response.Result.OK, response.getResult());
//        assertEquals("NORTH", response.getState().get("direction"));
//        assertEquals("NORMAL", response.getState().get("status"));
//    }
//
//    @Test
//    void multipleClientsCanLaunchDifferentRobots() throws IOException {
//        ServerClient client = new ServerClient();
//        client.connect();
//        Response response = client.sendRequest(Request.create("Bob", "Launch"));
//
//        assertEquals("NORTH", response.getState().get("direction"));
//        assertEquals("NORMAL", response.getState().get("status"));
//
//        ServerClient client1 = new ServerClient();
//        client1.connect();
//        response = client1.sendRequest(Request.create("Bob", "Launch"));
//
//        assertEquals("NORTH", response.getState().get("direction"));
//        assertEquals("NORMAL", response.getState().get("status"));
//    }
//
//    @Test void multipleClientsCanLaunchRobotsWithSameName() throws IOException {
//        ServerClient client = new ServerClient();
//        client.connect();
//        Response response = client.sendRequest(Request.create("Bob", "Launch"));
//
//        assertEquals(Response.Result.OK, response.getResult());
//        assertEquals("NORTH", response.getState().get("direction"));
//        assertEquals("NORMAL", response.getState().get("status"));
//
//        ServerClient client1 = new ServerClient();
//        client1.connect();
//        response = client1.sendRequest(Request.create("Bob", "Launch"));
//
//        assertEquals(Response.Result.OK, response.getResult());
//        assertEquals("NORTH", response.getState().get("direction"));
//        assertEquals("NORMAL", response.getState().get("status"));
//    }
//
//    @Test
//    void clientCannotUseRobotBeforeLaunch() throws IOException {
//        ServerClient client = new ServerClient();
//        client.connect();
//        Response response = client.sendRequest(Request.create("Bob", "Shutdown"));
//
//        assertEquals(Response.Result.ERROR, response.getResult());
//        assertEquals("Robot does not exist", response.getData().get("message"));
//    }
//
//    @Test
//    void clientCannotInteractWithDeadRobot() throws IOException {
//        ServerClient client = new ServerClient();
//        client.connect();
//        client.sendRequest(Request.create("Bob", "Launch"));
//        client.sendRequest(Request.create("Bob", "Shutdown"));
//
//        Response response = client.sendRequest(Request.create("Bob", "Shutdown"));
//        assertEquals(Response.Result.ERROR, response.getResult());
//        assertEquals("Robot does not exist", response.getData().get("message"));
//    }
//
//    private Process serverProcess(int port, int size, String obstacles) {
//        try {
//            ProcessBuilder ps = new ProcessBuilder(
//                    "java", "-jar", "Server.jar", "-p",
//                    String.valueOf(port), "-s", String.valueOf(size), "-o", obstacles);
//            Process process = ps.start();
//            Thread.sleep(3000);  // wait 3 seconds for the server program to start
//            return process;
//        } catch (IOException | InterruptedException exception) {
//            return null;
//        }
//    }
//}