package za.co.wethinkcode.toyworld.client;

import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintStream;
import java.net.Socket;

public class BasicClient {
    private Socket socket;
    private PrintStream out;
    private BufferedReader in;

    public void connect(String host, int port) throws IOException {
        socket = new Socket(host, port);
        out = new PrintStream(socket.getOutputStream());
        in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
    }

    public void connect() throws IOException {
        connect("localhost", 5000);
    }

    public void disconnect() throws IOException {
        out.close();
        in.close();
        socket.close();
    }

    public boolean isConnected() {
        return !socket.isClosed();
    }

    public void sendRequest(String request) {
        out.println(request);
    }

    public String getResponse() throws IOException {
        return in.readLine();
    }

    public String getRequestResponse(String robotName,String instruction) throws IOException {
        if (isConnected()) {
            JSONObject request = new JSONObject();
            String [] args = instruction.split(" ");
            String [] additionalArgs = new String [args.length-1];
            System.arraycopy(args, 1, additionalArgs, 0, args.length - 1);
            request
                    .put("robot",robotName)
                    .put("command",args[0])
                    .put("arguments",additionalArgs);

            sendRequest(request.toString());
            return new JSONObject(getResponse()).toString(4);
        }
        return null;
    }
}
