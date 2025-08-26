package za.co.wethinkcode.toyworld.world.maze;

import za.co.wethinkcode.toyworld.interfaces.Blockable;

import java.util.List;

/**
 * Interface to represent a maze. A World will be loaded with a Maze, and will delegate the work to check if a path is blocked by certain obstacles etc. to this maze instance.
 */
public interface IMaze extends Blockable {
    /**
     * @return the list of obstacles, or an empty list if no obstacles exist.
     */
    List<Obstacle> getObstacles();

    /**
     * @return all the pits in the world, or an empty list if no pits exist.
     */
    List<Pit> getPits();

    /**
     * @return all the objects in the world, or an empty list if no objects exist.
     */
    List<Blockable> getObjects();
}