package za.co.wethinkcode.toyworld.orm;

import net.lemnik.eodsql.BaseQuery;
import net.lemnik.eodsql.Select;
import net.lemnik.eodsql.Update;

import java.sql.SQLException;
import java.util.List;

/**
 * Defines methods for interacting with the world and object databases.
 */
public interface WorldDAI extends BaseQuery {
    String CREATE_WORLDS_SCHEMA_SQL =
            "CREATE TABLE IF NOT EXISTS worlds ("
                    + " name TEXT PRIMARY KEY,"
                    + " width INTEGER NOT NULL,"
                    + " height INTEGER NOT NULL,"
                    + " visibility INTEGER NOT NULL,"
                    + " reload INTEGER NOT NULL,"
                    + " repair INTEGER NOT NULL,"
                    + " mine INTEGER NOT NULL,"
                    + " max_shields INTEGER NOT NULL,"
                    + " max_shots INTEGER NOT NULL"
                    + ")";

    String DELETE_WORLDS_SCHEMA_SQL = "DROP TABLE IF EXISTS worlds";

    /**
     * Creates the 'worlds' table if it doesn't exist.
     */
    @Update(CREATE_WORLDS_SCHEMA_SQL)
    void createWorldTable() throws SQLException;

    /**
     * Deletes the 'worlds' table if it exists.
     */
    @Update(DELETE_WORLDS_SCHEMA_SQL)
    void deleteWorldTable() throws SQLException;

    /**
     * Adds a new world record to the 'worlds' table.
     *
     * @param worldDO The world data object to be added.
     */
    @Update(
            "INSERT INTO worlds "
                    + "(name, width, height, visibility, reload, repair, mine, max_shields, max_shots) "
                    + "VALUES "
                    + "(?{1.name}, ?{1.width}, ?{1.height}, ?{1.visibility}, ?{1.reload}, ?{1.repair}, "
                    + "?{1.mine}, ?{1.maxShields}, ?{1.maxShots})"
    )
    void addWorld(WorldDO worldDO) throws SQLException;

    /**
     * Retrieves a world record from the 'worlds' table based on the world name.
     *
     * @param worldName The unique name of the world.
     */
    @Select(
            "SELECT * FROM worlds "
                    + "WHERE name = ?{1}"
    )
    WorldDO getWorld(String worldName) throws SQLException;

    /**
     * Retrieves all world records from the 'worlds' table.
     *
     * @return A list of all world data objects.
     */
    @Select("SELECT * FROM worlds")
    List<WorldDO> getAllWorlds() throws SQLException;

    /**
     * Updates a world record in the 'worlds' table.
     *
     * @param worldDO The world data object with updated details.
     */
    @Update(
            "UPDATE worlds "
                    + "SET width = ?{1.width}, height = ?{1.height}, visibility = ?{1.visibility}, "
                    + "reload = ?{1.reload}, repair = ?{1.repair}, mine = ?{1.mine}, "
                    + "max_shields = ?{1.maxShields}, max_shots = ?{1.maxShots} "
                    + "WHERE name = ?{1.name}"
    )
    void updateWorld(WorldDO worldDO) throws SQLException;

    /**
     * Deletes a world record from the 'worlds' table.
     *
     * @param worldName The name of the world to be deleted.
     */
    @Update("DELETE FROM worlds WHERE name = ?{1}")
    void deleteWorld(String worldName) throws SQLException;

    String CREATE_BLOCKS_SCHEMA_SQL =
            "CREATE TABLE IF NOT EXISTS blocks ("
                    + " id INTEGER NOT NULL PRIMARY KEY AUTOINCREMENT,"
                    + " x1 INTEGER NOT NULL,"
                    + " y1 INTEGER NOT NULL,"
                    + " x2 INTEGER NOT NULL,"
                    + " y2 INTEGER NOT NULL,"
                    + " block_type TEXT NOT NULL,"
                    + " world_name TEXT NOT NULL"
                    + ")";

    String DELETE_BLOCKS_SCHEMA_SQL = "DROP TABLE IF EXISTS blocks";

    /**
     * Creates the 'blocks' table if it doesn't exist.
     */
    @Update(CREATE_BLOCKS_SCHEMA_SQL)
    void createBlocksTable() throws SQLException;

    /**
     * Deletes the 'blocks' table if it exists.
     */
    @Update(DELETE_BLOCKS_SCHEMA_SQL)
    void deleteBlocksTable() throws SQLException;

    /**
     * Adds a new object record to the 'blocks' table.
     *
     * @param blockDO The block data object to be added.
     */
    @Update(
            "INSERT INTO blocks "
                    + "(x1, y1, x2, y2, block_type, world_name) "
                    + "VALUES (?{1.x1}, ?{1.y1}, ?{1.x2}, "
                    + "?{1.y2}, ?{1.blockType}, ?{1.worldName})"
    )
    void addBlock(BlockDO blockDO) throws SQLException;

    /**
     * Retrieves all object records belonging to a specified world from the 'blocks' table.
     *
     * @param worldName The name of the world.
     * @return A list of block data objects.
     */
    @Select(
            "SELECT * "
                    + "FROM blocks "
                    + "WHERE world_name = ?{1}"
    )
    List<BlockDO> getObjectsByWorldName(String worldName) throws SQLException;

    /**
     * Deletes object records belonging to a specified world from the 'blocks' table.
     *
     * @param worldName The name of the world.
     */
    @Update(
            "DELETE FROM blocks "
                    + "WHERE world_name = ?{1}"
    )
    void deleteObjects(String worldName) throws SQLException;
}