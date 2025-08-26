package za.co.wethinkcode.toyworld.protocol;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ResponseTest {
    @Test
    void testGetResult() {
        Response response = new Response.Builder(true).build();
        assertEquals(Response.Result.OK, response.getResult());

        response = new Response.Builder(false).build();
        assertEquals(Response.Result.ERROR, response.getResult());
    }

    @Test
    void testFromJSON() {
        Response response = Response.fromJSON("{\"result\":\"ERROR\"," +
                "\"data\":{\"message\":\"Unsupported command\"}}");

        assertEquals(Response.Result.ERROR, response.getResult());
        assertEquals(Map.of("message", "Unsupported command"), response.getData());
    }

    @Test
    void testGetData() {
        Response response = Response.fromJSON("{\"result\":\"ERROR\"," +
                "\"data\":{\"message\":\"Unsupported command\"}}");

        assertEquals(Map.of("message", "Unsupported command"), response.getData());
    }

    @Test
    void testGetState() {
        Response response = Response.fromJSON("{\"result\":\"OK\",\"data\"" +
                ":{\"message\":\"Done!\"},\"state\":{\"position\":[1,5]}}");

        assertEquals(Map.of("position", List.of(1, 5)), response.getState());
    }
}