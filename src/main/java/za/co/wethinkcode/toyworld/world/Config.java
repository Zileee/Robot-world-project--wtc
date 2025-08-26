package za.co.wethinkcode.toyworld.world;

import org.json.JSONObject;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.util.List;
import java.util.Properties;

public class Config {
    private Integer [] dimensions = { 400, 400 };
    private Integer visibility = 10;
    private Integer reload = 5;
    private Integer repair = 5;
    private Integer mine = 5;
    private Integer maxShields = 5;
    private Integer maxShots = 5;

    public Config() {
    }

    public Integer getWidth() {
        return dimensions[0];
    }

    public Config setWidth(Integer width) {
        this.dimensions = new Integer[]{ width, dimensions[1] };
        return this;
    }

    public Integer getHeight() {
        return dimensions[1];
    }

    public Config setHeight(Integer height) {
        this.dimensions = new Integer[]{ dimensions[0], height };
        return this;
    }

    public Integer getVisibility() {
        return visibility;
    }

    public Config setVisibility(Integer visibility) {
        this.visibility = visibility;
        return this;
    }

    public Integer getReload() {
        return reload;
    }

    public Config setReload(Integer reload) {
        this.reload = reload;
        return this;
    }

    public Integer getRepair() {
        return repair;
    }

    public Config setRepair(Integer repair) {
        this.repair = repair;
        return this;
    }

    public Integer getMine() {
        return mine;
    }

    public Config setMine(Integer mine) {
        this.mine = mine;
        return this;
    }

    public Integer getMaxShields() {
        return maxShields;
    }

    public Config setMaxShields(Integer maxShields) {
        this.maxShields = maxShields;
        return this;
    }

    public Integer getMaxShots() {
        return maxShots;
    }

    public Config setMaxShots(Integer maxShots) {
        this.maxShots = maxShots;
        return this;
    }

    public JSONObject getJSON() {
        return new JSONObject()
                .put("dimensions", dimensions)
                .put("visibility", visibility)
                .put("reload", reload)
                .put("repair", repair)
                .put("mine", mine)
                .put("max-shields", maxShields)
                .put("max-shots", maxShots);
    }
}
