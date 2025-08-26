package za.co.wethinkcode.toyworld.world;

import org.json.JSONObject;
import za.co.wethinkcode.toyworld.interfaces.*;
import za.co.wethinkcode.toyworld.robotworld.DamageableRobot;
import za.co.wethinkcode.toyworld.robotworld.Direction;
import za.co.wethinkcode.toyworld.robotworld.IRobot;
import za.co.wethinkcode.toyworld.robotworld.States;
import za.co.wethinkcode.toyworld.world.maze.*;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

public abstract class AbstractWorld implements IWorld {
    private final List<IRobot> robots = new ArrayList<>();
    private final Position TOP_LEFT, TOP_RIGHT, BOTTOM_LEFT, BOTTOM_RIGHT;
    private final Config config;
    private final IMaze maze;
    private IRobot currentRobot;
    private String name;


    public AbstractWorld(Config config) {
        this(config, new RandomMaze());
    }

    public AbstractWorld() {
        this(new Config());
    }

    public AbstractWorld(Config config, IMaze maze) {
        this.config = config;
        this.maze = maze;
        int xRange = config.getWidth();
        int yRange = config.getHeight();
        TOP_LEFT = new Position(-xRange / 2, yRange / 2);
        TOP_RIGHT = new Position(xRange / 2, yRange / 2);
        BOTTOM_LEFT = new Position(-xRange / 2, -yRange / 2);
        BOTTOM_RIGHT = new Position(xRange / 2, -yRange / 2);
    }

    public AbstractWorld(Config config, String name) {
        this(config, new EmptyMaze());
        this.name = name;
    }

    @Override
    public String getName() {
        return this.name;
    }

    public void setName(String name) {
        this.name = name;
    }

    /**
     * @return the bottom left corner of the world
     */
    @Override
    public Position getBOTTOM_LEFT() {
        return BOTTOM_LEFT;
    }

    /**
     * @return the bottom right corner of the world
     */
    @Override
    public Position getBOTTOM_RIGHT() {
        return BOTTOM_RIGHT;
    }

    /**
     * @return the top left corner of the world.
     */
    @Override
    public Position getTOP_LEFT() {
        return TOP_LEFT;
    }

    /**
     * @return the top right corner of the world.
     */
    @Override
    public Position getTOP_RIGHT() {
        return TOP_RIGHT;
    }

    /**
     * Attempts to move the specified robot in the direction it is currently facing.
     *
     * @param robot   the robot to move
     * @param nrSteps steps to move in current direction
     * @return UpdateResponse based on outcome of the attempt SUCCESS if no problem
     * FAILED_OUTSIDE_WORLD if moving would place robot outside world, else FAILED_BLOCKED if blocked by anything
     * @throws UnknownRobotException if the specified robot is not in this world.
     */
    @Override
    public UpdateResponse updatePosition(IRobot robot, int nrSteps) throws UnknownRobotException {
        IRobot validRobot = validateRobot(robot);
        Position[] path = getCurrentDirection(validRobot).getPathFrom(getPosition(validRobot), nrSteps);
        List<Position> robotPositions = robots.stream().map(obj -> {
            int x = obj.getState().getJSONArray("position").getInt(0);
            int y = obj.getState().getJSONArray("position").getInt(1);
            return new Position(x, y);
        }).collect(Collectors.toList());
        for (Position position : path) {

            if (robotPositions.contains(position) && objectAt(position) != validRobot) {
                return UpdateResponse.FAILED_OBSTRUCTED;
            }

            if (isNewPositionAllowed(position) || objectAt(position) == validRobot) {
                ((Positional) validRobot).setPosition(position);
            } else {
                if (objectAt(position) instanceof  Pit) {
                    validRobot.setStatus(States.DEAD);
                    robots.remove(validRobot);
                    return UpdateResponse.PIT_FALL;
                } else if (maze.blocksPosition(position)) {
                    return UpdateResponse.FAILED_OBSTRUCTED;
                } else {
                    return UpdateResponse.FAILED_OUTSIDE_WORLD;
                }
            }
        }
        return UpdateResponse.SUCCESS;
    }

    /**
     * Updates the current direction then specified robot is facing in the world by cycling through the directions UP, RIGHT, BOTTOM, LEFT.
     *
     * @param robot     the robot to turn
     * @param turnRight if true, then turn 90 degrees to the right, else turn left.
     * @throws UnknownRobotException if the specified robot is not in the world
     */
    @Override
    public void updateDirection(IRobot robot, boolean turnRight) throws UnknownRobotException {
        IRobot validRobot = validateRobot(robot);
        if (validRobot instanceof Directional) {
            Direction currentDirection = ((Directional) validRobot).getDirection();
            int nextIndex = turnRight ? 1 : -1;
            nextIndex += currentDirection.ordinal() + Direction.values().length;
            nextIndex = nextIndex % Direction.values().length;
            ((Directional) validRobot).setDirection(Direction.values()[nextIndex]);
            return;
        }
        throw new IllegalArgumentException("Requires a Directional Robot");
    }

    /**
     * Attempts to fire a shot from the specified robot and find what that shot hit.
     *
     * @param robot the robot to shoot with.
     * @return the Damageable Object that was hit from shooting, null if nothing was hit.
     * @throws Shooting.EmptyMagazineException if the specified robot is out of ammunition
     * @throws UnknownRobotException           if the specified robot is not in the world
     */
    public Damageable shoot(IRobot robot) throws Shooting.EmptyMagazineException, UnknownRobotException {
        IRobot validRobot = validateRobot(robot);
        if (!(validRobot instanceof Shooting)) {
            throw new IllegalArgumentException("Requires a robot with Shooting abilities");
        }
        Shooting shootingRobot = (Shooting) validRobot;
        shootingRobot.shoot();
        Position[] flightPath = (shootingRobot).getDirection().getPathFrom(shootingRobot.getPosition(), 5);
        for (Position position : flightPath) {
            Object object = objectAt(position);
            if (object == robot) {
                continue;//Don't shoot yourself
            }
            if (object instanceof Damageable) {
                try {
                    ((Damageable) object).takeDamage();
                } catch (Damageable.NoMoreShieldsException e) {
                    if (object instanceof IRobot) {
                        ((IRobot) object).setStatus(States.DEAD);
                        robots.remove(object);
                    } else if (object instanceof Obstacle) {
                        maze.getObstacles().remove(object);
                    }
                }
                return (Damageable) object;
            }
            if (object instanceof Blockable) {
                break;
            }
        }
        return null;
    }

    /**
     * Attempts to get the position of the specified robot in the world
     *
     * @param robot the robot to get the position of
     * @return the current position of the specified robot
     * @throws UnknownRobotException if the robot is not in this world.
     */
    @Override
    public Position getPosition(IRobot robot) throws UnknownRobotException {
        IRobot validRobot = validateRobot(robot);
        if (validRobot instanceof Positional) {
            return ((Positional) validRobot).getPosition();
        }
        throw new IllegalArgumentException("Requires Positional Robot");
    }

    /**
     * Attempts to get the current direction of the specified robot
     *
     * @param robot the robot to get the direction of
     * @return the current direction of the specified robot
     * @throws UnknownRobotException if the robot is not in the world.
     */
    @Override
    public Direction getCurrentDirection(IRobot robot) throws UnknownRobotException {
        IRobot validRobot = validateRobot(robot);
        if (validRobot instanceof Directional) {
            return ((Directional) validRobot).getDirection();
        }
        throw new IllegalArgumentException("Requires Directional Robot");
    }


    /**
     * Checks if the new position will be allowed, i.e. falls within the constraints of the world, and does not overlap an obstacle.
     *
     * @param position the position to check
     * @return true if it is allowed, else false
     */
    @Override
    public boolean isNewPositionAllowed(Position position) {
        return position.isIn(TOP_LEFT, BOTTOM_RIGHT) && !maze.blocksPosition(position);

    }

    /**
     * Checks if the robot is at one of the edges of the world
     *
     * @param robot the robot to check if at edge
     * @return true if the robot's current is on one of the 4 edges of the world
     * @throws UnknownRobotException if the robot is not in this world.
     */
    @Override
    public boolean isAtEdge(IRobot robot) throws UnknownRobotException {
        IRobot validRobot = validateRobot(robot);
        if (validRobot instanceof Positional) {
            Position position = ((Positional) validRobot).getPosition();
            boolean atTop = position.inArea(TOP_LEFT, TOP_RIGHT);
            boolean atRight = position.inArea(BOTTOM_RIGHT, TOP_RIGHT);
            boolean atBottom = position.inArea(BOTTOM_LEFT, BOTTOM_RIGHT);
            boolean atLeft = position.inArea(BOTTOM_LEFT, TOP_LEFT);
            return atTop || atRight || atBottom || atLeft;
        }
        throw new IllegalArgumentException("Requires a Positional robot");
    }

    /**
     * Checks the surroundings of the specified robot and finds all the objects it can see
     *
     * @param robot the robot to check surroundings of
     * @return A Hashmap of all the visible Objects and their respective positions.
     * @throws UnknownRobotException if the specified robot is not in this world.
     */
    public List<JSONObject> checkSurroundings(IRobot robot) throws UnknownRobotException {
        List<JSONObject> objects = new ArrayList<>();

//        check if the robot is a valid robot
        IRobot validRobot = validateRobot(robot);
        // get the position of the robot
        if (validRobot instanceof Positional) {
            Position robotPosition = ((Positional) validRobot).getPosition();
            this.currentRobot = validRobot;
//            HashMap<Object, Position> objects = new HashMap<>();
            for (Direction direction : Direction.values()) {
                for (Position position : direction.getPathFrom(robotPosition,
                        Math.min(config.getVisibility(), config.getHeight() / 2))) {
                    Object object = objectAt(position);
                    if (getType(object) != null) {
                        JSONObject objectInfo = new JSONObject();
                        objectInfo.put("type", getType(object));
                        objectInfo.put("direction", direction.name());
                        objectInfo.put("distance", robotPosition.distanceTo(position));
                        objects.add(objectInfo);
                    }
                }}
            return objects;
        }
        throw new IllegalArgumentException("Requires a Positional robot");

    }

    /**
     * Searches through objects in the world to locate the object at the specified position
     *
     * @param position the position to check for an object at
     * @return the object located at that position returns null if no object found
     */
    private Object objectAt(Position position) {
        for (Blockable object : maze.getObjects()) {
            if (object.blocksPosition(position)) {
                return object;
            }
        }

        for (IRobot robot : robots) {
            if (robot instanceof Positional) {
                if (!robot.equals(currentRobot) && position.equals(((Positional) robot).getPosition())) {
                    return robot;
                }
            }
        }

        if (isAtEdge(position)) {
            return new Edge(position.getX(), position.getY());
        }
        return null;
    }

    private String getType(Object object) {
        if (object instanceof IRobot) {
            return "ROBOT";
        }  else if (object instanceof Edge) {
            return "EDGE";
        }else if (object instanceof Obstacle) {
            return "OBSTACLE";
        } else if (object instanceof Pit) {
            return "PIT";
        }
        return null;
    }


    @Override
    public Config getConfig() {
        return config;
    }

    @Override
    public void reset() {
        robots.clear();
    }

    @Override
    public IMaze getMaze() {
        return maze;
    }

    /**
     * Checks if the specified position falls on any of the edges of the world
     *
     * @param position the position to check
     * @return true if on any of the edges else false
     */
    public boolean isAtEdge(Position position) {
        boolean topEdge = position.isIn(TOP_LEFT, TOP_RIGHT);
        boolean rightEdge = position.isIn(TOP_RIGHT, BOTTOM_RIGHT);
        boolean bottomEdge = position.isIn(BOTTOM_LEFT, BOTTOM_RIGHT);
        boolean leftEdge = position.isIn(TOP_LEFT, BOTTOM_LEFT);
        return topEdge || rightEdge || bottomEdge || leftEdge;
    }

    @Override
    public IRobot getRobot(String name) throws UnknownRobotException {
        for (IRobot robot : robots) {
            if (robot.getName().equals(name)) { return robot; }
        }
        throw new UnknownRobotException();
    }

    @Override
    public List<IRobot> getRobots() {
        return robots;
    }

    /**
     * Attempts to create a robot in the world with the specified name
     *
     * @param name the name of the robot to create
     * @return the robot that was created
     * @throws WorldFullException if there is no valid locations to create a robot at
     */
    @Override
    public IRobot addRobot(String name) throws WorldFullException {
        ArrayList<Position> positions = new ArrayList<>();
        for (int x = BOTTOM_LEFT.getX(); x <= TOP_RIGHT.getX(); x++) {
            for (int y = BOTTOM_LEFT.getY(); y <= TOP_RIGHT.getY(); y++) {
                positions.add(new Position(x, y));
            }
        }

        Collections.shuffle(positions);
        // Find the index of the position [0, 0] in the shuffled list
        int indexOfZeroZero = positions.indexOf(new Position(0, 0));

        // Swap the element at the first index with the element at the index of [0, 0]
        Position temp = positions.get(0);
        positions.set(0, positions.get(indexOfZeroZero));
        positions.set(indexOfZeroZero, temp);

        for (Position position : positions) {
            if (availablePositions(position) == null) {
                IRobot robot = new DamageableRobot(
                        name,
                        position,
                        config.getMaxShots(),
                        config.getMaxShields());
                robots.add(robot);
                return robot;
            }
        }
        throw new WorldFullException();
    }

    /**
     * Checks whether a robot is a part of this world and returns the robot in this world if it is
     *
     * @param robot the robot to check
     * @return the robot that is in the world
     * @throws UnknownRobotException if the robot is not in this world
     */
    private IRobot validateRobot(IRobot robot) throws UnknownRobotException {
        int robotIndex = robots.indexOf(robot);
        if (robotIndex == -1) {
            throw new UnknownRobotException();
        }
        return robots.get(robotIndex);
    }
    private Object availablePositions(Position position){
        List<Obstacle> obstacles = getMaze().getObstacles();
        for (Obstacle obstacle : obstacles) {
            if (obstacle.blocksPosition(position)) {
                return obstacle;
            }
        }
        for (IRobot robot : robots) {
            if (robot instanceof Positional) {
                if (position.equals(((Positional) robot).getPosition())) {
                    return robot;
                }
            }
        }
        return null;
    }

    @Override
    public String toString() {
        StringBuilder stringBuilder = new StringBuilder();
        for (Obstacle obstacle : getMaze().getObstacles()) {
            stringBuilder.append(obstacle.getBottomLeftX());
            stringBuilder.append(",");
            stringBuilder.append(obstacle.getBottomLeftY());
            stringBuilder.append(" ");
        }
        return String.format(
                "[size: %d x %d, obstacles: %s, pits: none, mines: none, visibility: %d]",
                getConfig().getWidth(),
                getConfig().getHeight(),
                stringBuilder.toString().strip(),
                getConfig().getVisibility()
        ) ;
    }
}
