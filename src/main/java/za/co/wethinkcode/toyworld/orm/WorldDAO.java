package za.co.wethinkcode.toyworld.orm;

import net.lemnik.eodsql.EoDException;
import net.lemnik.eodsql.QueryTool;
import za.co.wethinkcode.toyworld.interfaces.Blockable;
import za.co.wethinkcode.toyworld.world.IWorld;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/**
 * Represents a Data Access Object (DAO) responsible for interacting with the world and object databases.
 */
public class WorldDAO {
    private final WorldDAI database;

    /**
     * Constructs a WorldDAO instance with a provided database connection.
     * Initializes world and object tables if they don't exist.
     *
     * @param connection The database connection.
     * @throws SQLException if a database error occurs.
     */
    public WorldDAO(Connection connection) throws SQLException {
        database = QueryTool.getQuery(connection, WorldDAI.class);
        createTableIfNotExist();
    }

    /**
     * Constructs a WorldDAO instance with a default SQLite database connection.
     * Initializes world and object tables if they don't exist.
     *
     * @throws SQLException if a database error occurs.
     */
    public WorldDAO() throws SQLException {
        this(DriverManager.getConnection("jdbc:sqlite:robot-world.db"));
    }

    /**
     * Adds a new world to the database.
     *
     * @param world The world to be added.
     * @return true if the world is added successfully, false if the name is taken.
     * @throws SQLException if a database error occurs.
     */
    public boolean addWorld(IWorld world) throws SQLException {
        if (database.getWorld(world.getName()) != null) {
            return false;
        }
        addObjects(world);
        database.addWorld(WorldDO
                .fromIWorld(world).setName(world.getName()));
        return true;
    }

    /**
     * Retrieves all worlds stored in the database.
     *
     * @return A map of world names to IWorld objects.
     * @throws SQLException if a database error occurs.
     */
    public Map<String, IWorld> getAllWorlds() throws SQLException {
        Map<String, IWorld> worlds = new HashMap<>();
        try {
            for (WorldDO worldDO : database.getAllWorlds()) {
                worlds.put(worldDO.getName(), createWorld(worldDO));
            }
        } catch (EoDException ignored) {
        }
        return worlds;
    }

    /**
     * Retrieves a specific world from the database by its name.
     *
     * @param worldName The unique name of the world.
     * @return An Optional containing the retrieved IWorld object, or empty if not found.
     * @throws SQLException if a database error occurs.
     */
    public Optional<IWorld> getWorld(String worldName) throws SQLException {
        WorldDO world = database.getWorld(worldName);
        return (world == null) ? Optional.empty() : Optional.of(createWorld(world));
    }

    /**
     * Updates the properties of a world in the database.
     *
     * @param world The updated world.
     * @throws SQLException if a database error occurs.
     */
    public void updateWorld(IWorld world) throws SQLException {
        deleteObjects(world.getName());
        addObjects(world);
        database.updateWorld(WorldDO
                .fromIWorld(world).setName(world.getName()));
    }

    /**
     * Deletes a specific world and its associated objects from the database.
     *
     * @param worldName The name of the world to be deleted.
     * @throws SQLException if a database error occurs.
     */
    public void deleteWorld(String worldName) throws SQLException {
        deleteObjects(worldName);
        database.deleteWorld(worldName);
    }

    /**
     * Creates the required database tables if they do not exist.
     *
     * @throws SQLException if a database error occurs.
     */
    private void createTableIfNotExist() throws SQLException {
        database.createWorldTable();
        database.createBlocksTable();
    }

    /**
     * Adds the objects associated with a world to the database.
     *
     * @param world The world whose objects need to be added.
     * @throws SQLException if a database error occurs.
     */
    private void addObjects(IWorld world) throws SQLException {
        try {
            for (Blockable object : world.getMaze().getObjects()) {
                database.addBlock(BlockDO.fromBlockable(object)
                        .setWorldName(world.getName()));
            }
        } catch (BlockDO.DatabaseParsingException exception) {
            throw new RuntimeException(exception);
        }
    }

    /**
     * Deletes the objects associated with a world from the database.
     *
     * @param worldName The name of the world whose objects need to be deleted.
     * @throws SQLException if a database error occurs.
     */
    private void deleteObjects(String worldName) throws SQLException {
        database.deleteObjects(worldName);
    }

    /**
     * Creates an IWorld object representation from a WorldDO data object.
     *
     * @param worldDO The WorldDO data object.
     * @return The corresponding IWorld object.
     * @throws SQLException if a database error occurs.
     */
    private IWorld createWorld(WorldDO worldDO) throws SQLException {
        IWorld world = worldDO.toIWorld();
        try {
            for (BlockDO blockDO :
                    database.getObjectsByWorldName(worldDO.getName())) {
                world.getMaze().getObjects().add(blockDO.toBlockable());
            }
        } catch (EoDException ignored) {
        } catch (BlockDO.DatabaseParsingException exception) {
            throw new RuntimeException(exception);
        }
        return world;
    }

    public static void main(String[] args) throws SQLException {
        System.out.println(new WorldDAO().getWorld("Earth"));
    }
}
