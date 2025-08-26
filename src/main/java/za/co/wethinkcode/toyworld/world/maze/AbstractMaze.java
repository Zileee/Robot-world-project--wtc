package za.co.wethinkcode.toyworld.world.maze;

import za.co.wethinkcode.toyworld.interfaces.Blockable;
import za.co.wethinkcode.toyworld.world.Position;

import java.util.ArrayList;
import java.util.List;

public abstract class AbstractMaze implements IMaze{
//    private final List<Obstacle> obstacles = new ArrayList<>();
    private final List<Blockable> objects = new ArrayList<>();

    @Override
    public List<Blockable> getObjects(){
        return objects;
    }

    @Override
    public List<Obstacle> getObstacles() {
        List<Obstacle> obstacles = new ArrayList<>();

        for (Blockable object : objects) {
            if (object instanceof Obstacle) {
                obstacles.add((Obstacle) object);
            }
        }
        return obstacles;
    }

    @Override
    public List<Pit> getPits(){
        List<Pit> pits = new ArrayList<>();
        for (Blockable object : objects) {
            if (object instanceof Pit) {
                pits.add((Pit) object);
            }
        }
        return pits;
    }

    @Override
    public boolean blocksPath(Position a, Position b) {
        for (Blockable block : objects){
            if (block.blocksPath(a,b)){
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean blocksPosition(Position position) {
        for(Blockable block : objects){
            if (block.blocksPosition(position)){
                return true;
            }
        }
        return false;
    }
}
