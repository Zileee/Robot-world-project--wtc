package za.co.wethinkcode.toyworld.api;

import picocli.CommandLine;
import za.co.wethinkcode.toyworld.orm.WorldDAO;

import java.sql.SQLException;
import java.util.Scanner;

public class Main implements Runnable {
    private static final Scanner scanner = new Scanner(System.in);

    @CommandLine.Option(names = {"-p", "--port"},
            description = "Port the server is listening on.")
    private int PORT = 5000;
    @CommandLine.Option(names = {"-s", "--size"},
            description = "Size of the world in the server.")
    private int SIZE = 2;
    @CommandLine.Option(names = {"-o", "--obstacles"},
            description = "Position of obstacles in world.")
    private String OBSTACLES = "none";
    @CommandLine.Option(names = {"-m", "--mines"},
            description = "Position of mines in world.")
    private String MINES = "none";

    @Override
    public void run() {
        final Server server;
        final WorldApi app;
        try {
            server = new Server(SIZE, OBSTACLES);
            app = new WorldApi(
                    new WorldController(server, new WorldDAO()), PORT);
            app.start();

            boolean shouldContinue = true;
            do {
                shouldContinue = handleCommands(server);
            } while (shouldContinue);

            app.stop();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    private boolean handleCommands(Server server) {
        String serverCommand = "";
        try {
            System.out.println("What do you want to do next");
            serverCommand = scanner.nextLine();
            System.out.println(Commands.getCommandWith(serverCommand)
                    .execute(server).toString(2));

            if (serverCommand.equalsIgnoreCase("quit")) {
                return false;
            }
        } catch (Commands.UnknownServerCommandException e) {
            System.out.printf("Server didn't understand the command '%s'.%n", serverCommand);
        }
        return true;
    }

    public static void main(String[] args) {
        new CommandLine(new Main()).execute(args);
    }
}
