package za.co.wethinkcode.toyworld.acceptanceTest;


import org.json.JSONObject;
import org.junit.jupiter.api.*;

import za.co.wethinkcode.toyworld.api.*;
import za.co.wethinkcode.toyworld.orm.WorldDAO;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.PrintStream;
import java.sql.SQLException;

import static org.junit.jupiter.api.Assertions.assertEquals;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
public class RestoreTest {
    private final PrintStream standardOut = System.out;
    private final InputStream standardIn = System.in;
    private final ByteArrayOutputStream outputStreamCaptor = new ByteArrayOutputStream();

    @BeforeEach
    public void setUp() {
        System.setOut(new PrintStream(outputStreamCaptor));
    }

    @AfterEach
    public void tearDown() {
        System.setOut(standardOut);
        System.setIn(standardIn);
    }

    private void verifyOutput(String[] actualOutput, String[] expectedOutput) {
        for (int i = actualOutput.length - 1, j = expectedOutput.length - 1; j > 0; i--, j--) {
            assertEquals(expectedOutput[j], actualOutput[i]);
        }
    }


    @Test
    void WorldRestoredSuccessfully(){
        // if
        InputStream mockedInput = new ByteArrayInputStream("RESTORE\nTestableWorld4\nQUIT\n".getBytes());
        System.setIn(mockedInput);
        Main.main(new String[]{"-p", "5000", "-o", "none", "-s", "1"});
        String[] actualOutput = outputStreamCaptor.toString().trim().split("\n");
        for (String s : actualOutput) {
            System.out.println(s);
        }

//        String[] expectedOutput = {"HAL> What must I do next?",
//                "[0,0] HAL> Shutting down..."};
//        verifyOutput(actualOutput, expectedOutput);

    }
}