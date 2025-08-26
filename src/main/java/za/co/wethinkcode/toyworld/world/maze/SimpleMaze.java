package za.co.wethinkcode.toyworld.world.maze;

public class SimpleMaze extends AbstractMaze{
    public SimpleMaze(){
        getObjects().add(new SquareObstacle(1,1));
    }
}
