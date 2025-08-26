package za.co.wethinkcode.toyworld.client;

import za.co.wethinkcode.toyworld.protocol.Request;
import za.co.wethinkcode.toyworld.protocol.Response;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintStream;
import java.net.Socket;

public class ServerClient {
    private Socket socket;
    private BufferedReader input;
    private PrintStream output;

    public void connect(String host, int port) throws IOException {
        this.socket = new Socket(host, port);
        this.input = new BufferedReader(new InputStreamReader(socket.getInputStream()));
        this.output = new PrintStream(socket.getOutputStream(), true);
    }

    public void connect() throws IOException {
        connect("localhost", 5000);
    }

    public void disconnect() throws IOException {
        input.close();
        output.close();
        socket.close();
    }

    public boolean isConnected() {
        return !socket.isClosed();
    }

    public Response sendRequest(Request request) throws IOException {
        output.println(request);
        return Response.fromJSON(input.readLine());
    }
}
