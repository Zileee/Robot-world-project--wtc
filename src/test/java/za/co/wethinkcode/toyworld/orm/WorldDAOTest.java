 package za.co.wethinkcode.toyworld.orm;
//
 import org.junit.jupiter.api.AfterEach;
 import org.junit.jupiter.api.BeforeEach;
 import org.junit.jupiter.api.Test;
 import za.co.wethinkcode.toyworld.orm.WorldDAO;
 import za.co.wethinkcode.toyworld.robotworld.DamageableRobot;

 import java.sql.Connection;
 import java.sql.DriverManager;
 import java.sql.SQLException;

 import static org.junit.jupiter.api.Assertions.*;

 class WorldDAOTest {
     WorldDAO db = new WorldDAO();

     WorldDAOTest() throws SQLException {
     }


     @AfterEach
     void tearDown(){

     }

     @Test
     void testGetWorld() throws SQLException{
         assertEquals(2, db.getWorld("James").get().getConfig().getWidth());
     }
     @Test
     void testGetWorldHeight() throws SQLException {
         assertEquals(2, db.getWorld("James").get().getConfig().getHeight());
     }

 }