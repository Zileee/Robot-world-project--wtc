package za.co.wethinkcode.toyworld.interfaces;

import za.co.wethinkcode.toyworld.robotworld.Direction;

public interface Directional {
    /**
     * @return the objects direction in correspondence with a compass needle.
     */
    Direction getDirection();

    /**
     * Sets the objects direction to the specified direction.
     * @param direction objects new direction.
     */
    void setDirection(Direction direction);
}
