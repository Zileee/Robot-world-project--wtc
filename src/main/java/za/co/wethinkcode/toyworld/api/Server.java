package za.co.wethinkcode.toyworld.api;

import za.co.wethinkcode.toyworld.world.AbstractWorld;
import za.co.wethinkcode.toyworld.world.Config;
import za.co.wethinkcode.toyworld.world.IWorld;
import za.co.wethinkcode.toyworld.world.maze.AbstractMaze;
import za.co.wethinkcode.toyworld.world.maze.Obstacle;
import za.co.wethinkcode.toyworld.world.maze.SquareObstacle;
import za.co.wethinkcode.toyworld.world.maze.SquarePit;

import java.util.ArrayList;
import java.util.List;

public class Server {
    private IWorld world;

    public Server(int size, String obstacles) {
        generateWorld(size, obstacles);
        System.out.println("* Creating World.. " + world);
    }

    public IWorld getWorld() {
        return world;
    }

    public Server setWorld(IWorld world) {
        this.world = world;
        return this;
    }

    private void generateWorld(int size, String obstacles) {
        IWorld world = new AbstractWorld(
                new Config().setHeight(size).setWidth(size), new AbstractMaze() {}) {};
        if (!obstacles.equalsIgnoreCase("none")) {
            world.getMaze().getObjects().addAll(generateObstacle(obstacles));
        }

        this.world = world;
    }

    private List<Obstacle> generateObstacle(String obstacles) {
        List<Obstacle> obstacleList = new ArrayList<>();
        for (String coord : obstacles.split(" ")) {
            obstacleList.add(new SquareObstacle(
                    Integer.parseInt(coord.split(",")[0]),
                    Integer.parseInt(coord.split(",")[1])
            ));
        }
        return obstacleList;
    }

    public static abstract class RequestException extends Exception {
        public RequestException(String message) {
            super(message);
        }
    }

    public static class RobotNameAlreadyTakenException extends RequestException {
        public RobotNameAlreadyTakenException() {
            super("Too many of you in this world");
        }
    }

    public static class UnknownRobotException extends RequestException {
        public UnknownRobotException() {
            super("Robot does not exist");
        }
    }

    public static class UnknownClientException extends RequestException {
        public UnknownClientException() {
            super("Unknown Client");
        }
    }
}
