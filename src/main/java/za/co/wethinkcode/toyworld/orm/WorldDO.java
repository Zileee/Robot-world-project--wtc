package za.co.wethinkcode.toyworld.orm;

import net.lemnik.eodsql.Call;
import net.lemnik.eodsql.ResultColumn;
import org.json.JSONObject;
import za.co.wethinkcode.toyworld.interfaces.Blockable;
import za.co.wethinkcode.toyworld.world.AbstractWorld;
import za.co.wethinkcode.toyworld.world.Config;
import za.co.wethinkcode.toyworld.world.IWorld;

import java.util.stream.Collectors;

/**
 * Data object that models records retrieved from the world database.
 */
public class WorldDO {
    private String name;
    private Integer width;
    private Integer height;
    private Integer visibility;
    private Integer reload;
    private Integer repair;
    private Integer mine;
    private Integer maxShields;
    private Integer maxShots;
    private BlockDO[] blocks;

    public WorldDO() {
    }

    public String getName() {
        return name;
    }

    @ResultColumn(value = "name")
    public WorldDO setName(String name) {
        this.name = name;
        return this;
    }

    public Integer getWidth() {
        return width;
    }

    @ResultColumn(value = "width")
    public WorldDO setWidth(Integer width) {
        this.width = width;
        return this;
    }

    public Integer getHeight() {
        return height;
    }

    @ResultColumn(value = "height")
    public WorldDO setHeight(Integer height) {
        this.height = height;
        return this;
    }

    public Integer getVisibility() {
        return visibility;
    }

    @ResultColumn(value = "visibility")
    public WorldDO setVisibility(Integer visibility) {
        this.visibility = visibility;
        return this;
    }

    public Integer getReload() {
        return reload;
    }

    @ResultColumn(value = "reload")
    public WorldDO setReload(Integer reload) {
        this.reload = reload;
        return this;
    }

    public Integer getRepair() {
        return repair;
    }

    @ResultColumn(value = "repair")
    public WorldDO setRepair(Integer repair) {
        this.repair = repair;
        return this;
    }

    public Integer getMine() {
        return mine;
    }

    @ResultColumn(value = "mine")
    public WorldDO setMine(Integer mine) {
        this.mine = mine;
        return this;
    }

    public Integer getMaxShields() {
        return maxShields;
    }

    @ResultColumn(value = "max_shields")
    public WorldDO setMaxShields(Integer maxShields) {
        this.maxShields = maxShields;
        return this;
    }

    public Integer getMaxShots() {
        return maxShots;
    }

    @ResultColumn(value = "max_shots")
    public WorldDO setMaxShots(Integer maxShots) {
        this.maxShots = maxShots;
        return this;
    }

    public BlockDO[] getBlocks() {
        return blocks;
    }

    public WorldDO setBlocks(BlockDO[] blocks) {
        this.blocks = blocks;
        return this;
    }

    /**
     * Create an IWorld object with the provided specifications.
     *
     * @return IWorld object representing the world.
     */
    public IWorld toIWorld() {
        Config config = new Config()
                .setWidth(width)
                .setHeight(height)
                .setVisibility(visibility)
                .setReload(reload)
                .setRepair(repair)
                .setMine(mine)
                .setMaxShields(maxShields)
                .setMaxShots(maxShots);
        return new AbstractWorld(config, name) {
        };
    }

    /**
     * Converts an IWorld object to a WorldDO data object.
     *
     * @param world IWorld object to be converted.
     * @return World object representing the world.
     */
    public static WorldDO fromIWorld(IWorld world) {
        Config config = world.getConfig();

        BlockDO[] blocks = world.getMaze().getObjects().stream().map(obj -> {
            try {
                return BlockDO.fromBlockable(obj);
            } catch (BlockDO.DatabaseParsingException e) {
                throw new RuntimeException(e);
            }
        }).toArray(BlockDO[]::new);


        return new WorldDO()
                .setName(world.getName())
                .setWidth(config.getWidth())
                .setHeight(config.getHeight())
                .setVisibility(config.getVisibility())
                .setReload(config.getReload())
                .setRepair(config.getRepair())
                .setMine(config.getMine())
                .setMaxShields(config.getMaxShields())
                .setMaxShots(config.getMaxShots())
                .setBlocks(blocks);
    }
}