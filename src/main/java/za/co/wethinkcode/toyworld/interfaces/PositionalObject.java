package za.co.wethinkcode.toyworld.interfaces;

import za.co.wethinkcode.toyworld.world.Position;


public interface PositionalObject extends Blockable {
    /**
     * @return the top-left coordinates of the object.
     */
    Position getTopLeft();

    /**
     * @return the bottom-right coordinates of the object.
     */
    Position getBottomRight();
}
