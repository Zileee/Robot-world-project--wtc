package za.co.wethinkcode.toyworld.interfaces;

import za.co.wethinkcode.toyworld.world.Position;

public interface Positional {
    /**
     * @return the coordinates of the object within the world.
     */
    Position getPosition();

    /**
     * Sets the position of an object to the specified position.
     * @param position the objects new position.
     */
    void setPosition(Position position);
}
