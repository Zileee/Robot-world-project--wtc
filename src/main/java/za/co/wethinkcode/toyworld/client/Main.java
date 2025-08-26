package za.co.wethinkcode.toyworld.client;

import za.co.wethinkcode.toyworld.protocol.Request;
import za.co.wethinkcode.toyworld.protocol.Response;

import java.io.IOException;
import java.util.List;
import java.util.Random;
import java.util.Scanner;

public class Main {
    private static final Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) throws IOException {
        ServerClient client = new ServerClient();
        client.connect();

        String name;
        Response response;

        do {
            name = getInput("What would you like to name your robot?");
            response = client.sendRequest(Request.create(name, "launch"+" "+randomRobotType()));
            System.out.println(response.toString(4));
        } while (response.getResult().equals(Response.Result.ERROR));

        String instruction;
        do {
            instruction = getInput(name + "> What must I do next?");
            response = client.sendRequest(Request.create(name, instruction));
            System.out.println(response.toString(4));
        } while (response.getResult().equals(Response.Result.ERROR) || !response.getState().containsValue("DEAD"));
    }

    private static String randomRobotType(){
        StringBuilder list = new StringBuilder();
        RobotType[] robotTypes = RobotType.values();
        Random rand = new Random();
        int randomChoice = new Random().nextInt(robotTypes.length);
        RobotType type = robotTypes[randomChoice];
        list.append(type.getName()).append(" "+type.getShield()).append(" "+type.getShots());
        System.out.println(list);
        return list.toString();
    }

    private static String getInput(String prompt) {
        String input;

        do {
            System.out.println(prompt);
            input = scanner.nextLine();
        } while (input.isBlank());

        return input;
    }
}
