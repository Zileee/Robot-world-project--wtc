package za.co.wethinkcode.toyworld.protocol;

import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;

import static org.apache.commons.lang3.ObjectUtils.*;

/**
 * Data transfer object to model requests sent over the server socket connection.
 */
public class Request {
    private final String robot;  // required
    private final String command;  // required
    private final List<String> arguments;  //optional

    private Request(Builder builder) {
        this.robot = builder.robot;
        this.command = builder.command;
        this.arguments = List.copyOf(firstNonNull(builder.arguments, List.of()));
    }

    // Only contains getters ensuring that the object is read-only and immutable
    public String getRobot() {
        return robot;
    }

    public String getCommand() {
        return command;
    }

    public List<String> getArguments() {
        return arguments;
    }

    @Override
    public String toString() {
        return new JSONObject(this).toString();
    }

    public String toString(int indent) {
        return new JSONObject(this).toString(indent);
    }

    /**
     * Generates a Request data transfer object from the provided source string.
     * @param source json string to be converted into a request object
     * @return Request created from the provided source json string
     */
    public static Request fromJSON(String source) {
        JSONObject json = new JSONObject(source);
        List<String> arguments = new ArrayList<>();

        for (Object obj : json.getJSONArray("arguments")) {
            arguments.add(obj.toString()); // request arguments
        }

        return new Builder(json.getString("robot"), json.getString("command"))
                .arguments(arguments).build();
    }

    public static Request create(String robotName, String instruction) {
        String[] args = instruction.toLowerCase().split(" ");
        return new Builder(robotName, args[0]).arguments(Arrays.copyOfRange(args,1, args.length)).build();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Request request = (Request) o;
        return Objects.equals(robot, request.robot) && Objects.equals(command, request.command) && Objects.equals(arguments, request.arguments);
    }

    @Override
    public int hashCode() {
        return Objects.hash(robot, command, arguments);
    }

    /**
     * Builder class used for the creation of the request data transfer object.
     */
    public static final class Builder {

        private final String robot;
        private final String command;
        private List<String> arguments;

        public Builder(String robot, String command) {
            this.robot = robot;
            this.command = command;
        }

        public Builder arguments(List<String> arguments) {
            this.arguments = arguments;
            return this;
        }

        public Builder arguments(String... arguments) {
            return arguments(List.of(arguments));
        }

        /**
         * @return Request data transfer object generated from the builder class.
         */
        public Request build() {
            return new Request(this);
        }
    }
}