package za.co.wethinkcode.toyworld.world.maze;

import za.co.wethinkcode.toyworld.interfaces.PositionalObject;
import za.co.wethinkcode.toyworld.world.Position;

import java.util.Objects;

public class SquarePit implements Pit {
    private final Position BOTTOM_LEFT;
    private final Position BOTTOM_RIGHT;
    private final Position TOP_LEFT;
    private final int size;
    public SquarePit(int x, int y){
        this(x,y,0);
    }

    public SquarePit(int x, int y, int size){
        BOTTOM_RIGHT = new Position(x + size, y);
        TOP_LEFT = new Position(x, y + size);
        BOTTOM_LEFT = new Position(x,y);
        this.size = size;
    }
    public int getBottomLeftX() {
        return BOTTOM_LEFT.getX();
    }

    public int getBottomLeftY() {
        return BOTTOM_LEFT.getY();
    }

    public int getSize() {
        return size;
    }

    @Override
    public boolean blocksPosition(Position position) {
//        Position topLeft = new Position(getBottomLeftX(),getBottomLeftY()+size);
//        Position bottomRight = new Position(getBottomLeftX()+size,getBottomLeftY());
        return position.isIn(getTopLeft(),getBottomRight());
    }

    @Override
    public boolean blocksPath(Position a, Position b) {
        for(int x = Math.min(a.getX(),b.getX()); x<=Math.max(a.getX(),b.getX()); x++){
            if(blocksPosition(new Position(x,a.getY()))){
                return true;
            }
        }
        for(int y = Math.min(a.getY(),b.getY()); y<= Math.max(a.getY(),b.getY()); y++){
            if(blocksPosition(new Position(a.getX(),y))){
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof SquarePit)) return false;
        SquarePit that = (SquarePit) o;
        return getSize() == that.getSize() && BOTTOM_LEFT.equals(that.BOTTOM_LEFT);
    }

    @Override
    public int hashCode() {
        return Objects.hash(BOTTOM_LEFT, getSize());
    }

    @Override
    public String toString() {
        return "SquarePit{" +
                "BOTTOM_LEFT=" + BOTTOM_LEFT +
                ", size=" + size +
                '}';
    }

    @Override
    public Position getBottomRight(){
        return BOTTOM_RIGHT;
    }

    @Override
    public Position getTopLeft(){
        return TOP_LEFT;
    }
}
