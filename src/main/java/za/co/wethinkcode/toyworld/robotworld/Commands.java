package za.co.wethinkcode.toyworld.robotworld;

import org.json.JSONArray;
import org.json.JSONObject;
import za.co.wethinkcode.toyworld.interfaces.*;
import za.co.wethinkcode.toyworld.api.Server;
import za.co.wethinkcode.toyworld.world.IWorld;

import java.util.List;
import java.util.Locale;

public enum Commands {
    WORLD {
        @Override
        public JSONObject execute(Server server, String robotName, String[] args) throws Server.RequestException, IWorld.WorldException {
            JSONObject result = new JSONObject()
                    .put("result", "OK")
                    .put("data", server.getWorld().getConfig().getJSON());
            return result;
        }
    }, LAUNCH {
        @Override
        public JSONObject execute(Server server, String robotName, String[] args)
                throws Server.RequestException, IWorld.WorldException{
            try {
                try {
                    if (Commands.getRobot(server, robotName) != null) {
                        throw new Server.RobotNameAlreadyTakenException();
                    }
                } catch (IWorld.UnknownRobotException ignored) {}

                IWorld world = server.getWorld();
                IRobot robot = world.addRobot(robotName);
                System.out.printf(" >* Launching Robot %s", robotName);
                System.out.println(robot.getState());
                JSONObject data = world.getConfig().getJSON().put("position",
                        new JSONArray(world.getPosition(robot).toString()));
                return STATE.execute(server, robotName, args).put("data", data);

            } catch (NullPointerException exception) {
                throw new Server.UnknownClientException();
            }
        }
    }, FORWARD {
        @Override
        public JSONObject execute(Server server, String robotName, String[] args) throws Server.RequestException, IWorld.WorldException {
            IRobot robot = Commands.getRobot(server, robotName);
            JSONObject data = new JSONObject();

            int nrSteps = Integer.parseInt(args[0]);
            switch(server.getWorld().updatePosition(robot, nrSteps)){
                case SUCCESS:
                    data.put("message","Done");
                    break;
                case FAILED_OUTSIDE_WORLD:
                    data.put("message","At the " + robot.getState().get("direction").toString() + " edge");
                    break;
                case FAILED_OBSTRUCTED:
                    data.put("message","Obstructed");
                    break;
                case PIT_FALL:
                    data.put("message", "Fell");
            }
            return STATE.execute(server, robotName, args).put("data",data);
        }
    }, BACK {
        @Override
        public JSONObject execute(Server server, String robotName, String[] args) throws Server.RequestException, IWorld.WorldException {
            IRobot robot = Commands.getRobot(server, robotName);
            JSONObject data = new JSONObject();

            List<Direction> directions = List.of(Direction.values());
            int idx = (directions.indexOf(robot.getState().getEnum(
                    Direction.class, "direction")) + 2) % 3;
            System.out.println();

            int nrSteps = Integer.parseInt(args[0]);
            switch(server.getWorld().updatePosition(robot, -nrSteps)){
                case SUCCESS:
                    data.put("message","Done");
                    break;
                case FAILED_OUTSIDE_WORLD:
                    data.put("message","At the " + directions.get(idx) + " edge");
                    break;
                case FAILED_OBSTRUCTED:
                    data.put("message","Obstructed");
                    break;
                case PIT_FALL:
                    data.put("message", "Fell");
            }
            return STATE.execute(server, robotName, args).put("data",data);
        }
    }, TURN {
        @Override
        public JSONObject execute(Server server, String robotName, String[] args) throws Server.RequestException, IWorld.WorldException {
            boolean turnRight;
            IRobot robot = Commands.getRobot(server, robotName);
            try{
                turnRight = args[0].equalsIgnoreCase("right");
            }catch (ArrayIndexOutOfBoundsException e){
                turnRight = true;
            }
            server.getWorld().updateDirection(robot, turnRight);
            return STATE.execute(server, robotName, args);
        }
    }, SHUTDOWN {
        @Override
        public JSONObject execute(Server server, String robotName, String[] args) throws Server.RequestException, IWorld.WorldException {
            IRobot robot = Commands.getRobot(server, robotName);
            robot.setStatus(States.DEAD);
            JSONObject response = STATE.execute(server, robotName, args);
            System.out.println(" * Client disconnected: Removing robot: Robot" + robot.getState().toMap());
            server.getWorld().getRobots().remove(robot);
            return response;
        }
    }, OFF {
        @Override
        public JSONObject execute(Server server, String robotName, String[] args) throws Server.RequestException, IWorld.WorldException {
            return SHUTDOWN.execute(server, robotName, args);
        }
    }, LOOK {
        @Override
        public JSONObject execute(Server server, String robotName, String[] args) throws Server.RequestException, IWorld.WorldException {
            IRobot robot = Commands.getRobot(server, robotName);
            JSONObject data = new JSONObject();

            List<JSONObject> objects = server.getWorld().checkSurroundings(robot);
            data.put("visibility", server.getWorld().getConfig().getVisibility());
            for (JSONObject object : objects) {
                data.append("objects", object);
            }
            return STATE.execute(server, robotName, args).put("data", data);
        }
    }, SHOOT {
        @Override
        public JSONObject execute(Server server, String robotName, String[] args) throws Server.RequestException, IWorld.WorldException {
            IRobot robot = Commands.getRobot(server, robotName);
            if (robot.getStatus() == States.RELOAD) {
                robot.setStatus(States.NORMAL);
                throw new Server.RequestException("Currently Reloading Try Again") {};
            }
            try{
                Damageable objectHit = server.getWorld().shoot(robot);
                JSONObject data = new JSONObject();
                if(objectHit instanceof StateHaving){
                    data.put("state",((StateHaving) objectHit).getState());
                }
                if(objectHit instanceof Named){
                    data.put(objectHit.getClass().getSimpleName(),((Named) objectHit).getName());
                }else if(objectHit != null){
                    data.put("type",objectHit.getClass().getSimpleName());
                }
                if(objectHit instanceof Positional && robot instanceof Positional){
                    data.put("distance", ((Positional) robot).getPosition().distanceTo(
                            ((Positional) objectHit).getPosition()));
                }
                if(objectHit == null){
                    data.put("message","Miss");
                }else{
                    data.put("message","Hit");
                }
                return new JSONObject().put("state",robot.getState()).put("data",data);
            }catch (Shooting.EmptyMagazineException e){
                throw new Server.RequestException(e.getMessage()) {};
            }
        }
    }, REPAIR {
        @Override
        public JSONObject execute(Server server, String robotName, String[] args) throws Server.RequestException, IWorld.WorldException {
            IRobot robot = Commands.getRobot(server, robotName);
            if (robot instanceof Damageable) {
                try{
                    ((Damageable) robot).repair(Integer.parseInt(args[0]));
                }catch (ArrayIndexOutOfBoundsException | NumberFormatException e){
                    ((Damageable) robot).repair(1);
                }
            }
            robot.setStatus(States.REPAIR);
            return STATE.execute(server, robotName, args);
        }
    }, RELOAD {
        @Override
        public JSONObject execute(Server server, String robotName, String[] args) throws Server.RequestException, IWorld.WorldException {
            IRobot robot = Commands.getRobot(server, robotName);
            if (robot instanceof Shooting) {
                try{
                    ((Shooting) robot).reload(Integer.parseInt(args[0]));
                }catch (ArrayIndexOutOfBoundsException | NumberFormatException e){
                    ((Shooting) robot).reload(1);
                }
            }
            robot.setStatus(States.RELOAD);
            return STATE.execute(server, robotName, args);
        }
    }, STATE {
        @Override
        public JSONObject execute(Server server, String robotName, String[] args) throws Server.RequestException, IWorld.WorldException{
            IRobot robot = server.getWorld().getRobot(robotName);
            JSONObject result = new JSONObject();
            JSONObject data = new JSONObject();
            data.put("message","Done");
            return result.put("state",robot.getState()).put("data", data);
        }
    };
    public abstract JSONObject execute(Server server, String robotName, String[] args) throws Server.RequestException, IWorld.WorldException;

    public static Commands getCommandWith(String commandName) throws UnknownRobotCommandException{
        try {
            return valueOf(commandName.toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException exception) {
            throw new UnknownRobotCommandException();
        }
    }

    private static IRobot getRobot(Server server, String robotName) throws IWorld.UnknownRobotException {
            return server.getWorld().getRobot(robotName);
    }

    public static class UnknownRobotCommandException extends Exception {
        public UnknownRobotCommandException() {super("Unsupported command");}
    }
}
