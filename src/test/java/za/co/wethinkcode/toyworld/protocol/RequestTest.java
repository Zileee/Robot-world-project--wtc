package za.co.wethinkcode.toyworld.protocol;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class RequestTest {
    @Test
    void testCreateValidRequest() {
        Request request = Request.create("Hal", "launch");
        assertEquals("{\"robot\":\"Hal\",\"arguments\":" +
                "[],\"command\":\"launch\"}", request.toString());

        request = Request.create("Hal", "launch shooter 5 5");
        assertEquals("{\"robot\":\"Hal\",\"arguments\":" +
                        "[\"shooter\",\"5\",\"5\"],\"command\":\"launch\"}", request.toString());

        request = Request.create("Hal", "luanch");
        assertEquals("{\"robot\":\"Hal\",\"arguments\":" +
                "[],\"command\":\"luanch\"}", request.toString());
    }

    @Test
    void testFromJSON() {
        String json = "{\"robot\": \"Hal\",\"command\": \"launch\",\"arguments\":" +
                " [\"shooter\", \"5\", \"5\"]}";
        Request request = Request.fromJSON(json);

        assertEquals(Request.create("Hal", "launch shooter 5 5"), request);
        assertEquals(new Request.Builder("Hal", "launch")
                .arguments("shooter", "5", "5").build(), request);
    }

    @Test
    void testGetRobot() {
        Request request = Request.create("Hal", "launch shooter 5 5");
        assertEquals("Hal", request.getRobot());
    }

    @Test
    void testGetCommand() {
        Request request = Request.create("Hal", "launch shooter 5 5");
        assertEquals("launch", request.getCommand());
    }

    @Test
    void testGetArguments() {
        Request request = Request.create("Hal", "launch shooter 5 5");
        assertEquals(List.of("shooter", "5", "5"), request.getArguments());
    }

    @Test
    public void testToString() {
        Request request = Request.create("Hal", "launch shooter 5 5");

        String json = "{\"robot\":\"Hal\",\"arguments\":" +
                "[\"shooter\",\"5\",\"5\"],\"command\":\"launch\"}";
        assertEquals(json, request.toString());
    }
}