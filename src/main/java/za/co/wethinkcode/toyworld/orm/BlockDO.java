package za.co.wethinkcode.toyworld.orm;

import net.lemnik.eodsql.ResultColumn;
import za.co.wethinkcode.toyworld.interfaces.Blockable;
import za.co.wethinkcode.toyworld.world.maze.Obstacle;
import za.co.wethinkcode.toyworld.world.maze.Pit;
import za.co.wethinkcode.toyworld.world.maze.SquareObstacle;
import za.co.wethinkcode.toyworld.world.maze.SquarePit;

/**
 * Data Object (DO) that represents records within the blocks table.
 */
public class BlockDO {
    private Integer x1;
    private Integer y1;
    private Integer x2;
    private Integer y2;
    private String blockType;
    private String worldName;

    /**
     * Default constructor.
     */
    public BlockDO() {
    }

    public Integer getX1() {
        return x1;
    }

    @ResultColumn(value = "x1")
    public BlockDO setX1(Integer x1) {
        this.x1 = x1;
        return this;
    }

    public Integer getY1() {
        return y1;
    }

    @ResultColumn(value = "y1")
    public BlockDO setY1(Integer y1) {
        this.y1 = y1;
        return this;
    }

    public Integer getX2() {
        return x2;
    }

    @ResultColumn(value = "x2")
    public BlockDO setX2(Integer x2) {
        this.x2 = x2;
        return this;
    }

    public Integer getY2() {
        return y2;
    }

    @ResultColumn(value = "y2")
    public BlockDO setY2(Integer y2) {
        this.y2 = y2;
        return this;
    }

    public String getBlockType() {
        return blockType;
    }

    @ResultColumn(value = "block_type")
    public BlockDO setBlockType(String blockType) {
        this.blockType = blockType;
        return this;
    }

    public String getWorldName() {
        return worldName;
    }

    @ResultColumn(value = "world_name")
    public BlockDO setWorldName(String worldName) {
        this.worldName = worldName;
        return this;
    }

    /**
     * Converts the block to a Blockable object based on the blockType.
     * @return Blockable object representing the block.
     */
    public Blockable toBlockable() throws DatabaseParsingException {
        switch (blockType) {
            case "OBSTACLE":
                return new SquareObstacle(getX2(), getY1(), getX1() - getX2());
            case "PIT":
                return new SquarePit(getX2(), getY1(), getX1() - getX2());
            default:
                throw new DatabaseParsingException("Unknown Block Type: " + blockType);
        }
    }

    /**
     * Converts a Blockable object to a BlockDO for database storage.
     * @param blockable Blockable object to be converted.
     * @return BlockDO object representing the block.
     */
    public static BlockDO fromBlockable(Blockable blockable) throws DatabaseParsingException {
        if (blockable instanceof Pit) {
            return pitToBlockDO((Pit) blockable);
        } else if (blockable instanceof Obstacle) {
            return obstacleToBlockDO((Obstacle) blockable);
        }
        throw new DatabaseParsingException(
                "Unsupported Blockable: "
                        + blockable.getClass().getSimpleName()
        );
    }

    private static BlockDO pitToBlockDO(Pit pit) {
        return new BlockDO()
                .setX1(pit.getBottomRight().getX())
                .setY1(pit.getBottomRight().getY())
                .setX2(pit.getTopLeft().getX())
                .setY2(pit.getTopLeft().getY())
                .setBlockType("PIT");
    }

    private static BlockDO obstacleToBlockDO(Obstacle obstacle) {
        return new BlockDO()
                .setX1(obstacle.getBottomRight().getX())
                .setY1(obstacle.getBottomRight().getY())
                .setX2(obstacle.getTopLeft().getX())
                .setY2(obstacle.getTopLeft().getY())
                .setBlockType("OBSTACLE");
    }

    public static class DatabaseParsingException extends Exception {
        public DatabaseParsingException(String message) {
            super(message);
        }
    }
}
