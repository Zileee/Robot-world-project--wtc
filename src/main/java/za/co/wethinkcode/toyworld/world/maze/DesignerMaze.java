package za.co.wethinkcode.toyworld.world.maze;

import java.util.List;

public class DesignerMaze extends AbstractMaze {

    public DesignerMaze() {}
    public DesignerMaze(List<Obstacle> obstacles) {
        for (Obstacle obstacle : obstacles) {
            getObjects().add(obstacle);
        }
    }

    public DesignerMaze(String obstacles) { // 1,1
        for (String obstacle : obstacles.split(" ")) {
            String[] pos = obstacle.split(",");
            getObjects().add(new SquareObstacle(
                    Integer.parseInt(pos[0]),
                    Integer.parseInt(pos[1])));
        }
        getObjects().add(new SquarePit(-1, -1));
    }
}
