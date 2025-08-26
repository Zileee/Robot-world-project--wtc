package za.co.wethinkcode.toyworld.api;

import org.json.JSONObject;
import za.co.wethinkcode.toyworld.orm.WorldDAO;
import za.co.wethinkcode.toyworld.robotworld.IRobot;
import za.co.wethinkcode.toyworld.world.IWorld;

import java.sql.SQLException;
import java.util.*;

public enum Commands {
    ROBOTS {
        @Override
        public JSONObject execute(Server server) {
            JSONObject robots = new JSONObject();
            for (IRobot robot : server.getWorld().getRobots()) {
                JSONObject info = robot.getState()
                        .put("name", robot.getName());
                robots.append("robots", info);
            }
            return robots;
        }
    }, DUMP {
        @Override
        public JSONObject execute(Server server) {
            JSONObject dump = ROBOTS.execute(server);
            dump.put("obstacles", server.getWorld().getMaze().getObstacles());
            dump.put("pits", server.getWorld().getMaze().getPits());
            return dump;
        }
    }, QUIT {
        @Override
        public JSONObject execute(Server server) {
            return new JSONObject().put("message", "Shutting Down.");
        }
    }, SAVE {
        @Override
        public JSONObject execute(Server server) {
            try {
                Scanner scanner = new Scanner(System.in);
                WorldDAO dao = new WorldDAO();

                System.out.println("What's the name of your world? ");
                String worldName = scanner.nextLine();

                server.getWorld().setName(worldName);
                if (!dao.addWorld(server.getWorld())) {
                    System.out.println("World already exists, Overwrite? (Y/n) ");
                    String answer = scanner.nextLine();

                    if (answer.isBlank() || answer.equalsIgnoreCase("y")) {
                        dao.updateWorld(server.getWorld());
                        System.out.println("World updated!");
                    } else {
                        System.out.println("Sorry, didn't understand '" + answer + "'.");
                    }
                } else {
                    System.out.println("World has been saved successfully.");
                }
            } catch (SQLException e) {
                throw new RuntimeException(e);
            }
            return new JSONObject().put("message", "Done!");
        }
    }, RESTORE {
        @Override
        public JSONObject execute(Server server) {
            try {
                Scanner scanner = new Scanner(System.in);
                WorldDAO dao = new WorldDAO();

                Map<String, IWorld> worlds = dao.getAllWorlds();
                String answer;
                Commands.displayWorlds(worlds);
                do {
                    System.out.println("Select World:");
                    answer = scanner.nextLine();
                } while (!worlds.containsKey(answer));
                server.setWorld(worlds.get(answer));
            } catch (SQLException exception) {
                throw new RuntimeException(exception);
            }
            return new JSONObject().put("message", "Done!");
        }
    };

    public abstract JSONObject execute(Server server);

    public static Commands getCommandWith(String commandName) throws UnknownServerCommandException {
        try {
            return valueOf(commandName.toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException exception) {
            throw new UnknownServerCommandException(commandName);
        }
    }

    private static void displayWorlds(Map<String, IWorld> worlds) {
        System.out.println("+" + "-".repeat(80) + "+");
        for (String worldName : worlds.keySet()) {
            System.out.println(worldName + " : " + worlds.get(worldName));
            System.out.println("+" + "-".repeat(80) + "+");
        }
    }

    public static class UnknownServerCommandException extends Exception {
        public UnknownServerCommandException(String command) {
            super("Unknown Server Command: " + command);
        }
    }
}
