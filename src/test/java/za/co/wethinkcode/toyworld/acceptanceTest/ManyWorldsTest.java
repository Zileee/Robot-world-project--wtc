//package za.co.wethinkcode.toyworld.acceptanceTest;
//
//import org.json.JSONObject;
//import org.junit.jupiter.api.AfterEach;
//import org.junit.jupiter.api.Test;
//import org.mockito.Mock;
//import za.co.wethinkcode.toyworld.server.Commands;
//import za.co.wethinkcode.toyworld.server.Server;
//
//import java.io.ByteArrayInputStream;
//import java.io.IOException;
//import java.util.Scanner;
//
//import static org.junit.jupiter.api.Assertions.assertEquals;
//import static org.mockito.Mockito.mock;
//import static org.mockito.Mockito.verify;
//import static org.powermock.api.mockito.PowerMockito.when;
//
//
//public class ManyWorldsTest {
//    private Server mockServer  = new Server(5000,1,"none");
//
//    public ManyWorldsTest() throws IOException {
//    }
//    @AfterEach
//    void
//
//    @Test
//    void SaveAWorldThatIsAlreadyInDataBase() throws Exception {
////      when i save a world with a name
//        Commands enumInstance = Commands.SAVE;
//        String input = "TestWorld3\n";
//         System.setIn(new ByteArrayInputStream(input.getBytes()));
//        JSONObject result = enumInstance.execute(mockServer);
//        assertEquals("world has been successfully saved",result.get("message").toString());
//
////      when i save another world with the same name it should update the old world
//        String input1 = "TestWorld3\n";
//        System.setIn(new ByteArrayInputStream(input1.getBytes()));
//        JSONObject result1 = enumInstance.execute(mockServer);
//
//        assertEquals("World updated successfully.",result1.get("message").toString());
//
//    }}
