package za.co.wethinkcode.toyworld.protocol;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.Map;
import java.util.Objects;

/**
 * Data transfer object to model responses sent over the server socket connection.
 */
public class Response {

    /** Enum indicating the success of the executed client request operation. */
    public enum Result { OK, ERROR }

    private final Result result;  // required
    private final Map<String, Object> data;  // optional
    private final Map<String, Object> state;  // optional

    private Response(Builder builder) {
        this.result = builder.result;
        this.data = builder.data;
        this.state = builder.state;
    }
    // Only contains getters ensuring that the object is read-only and immutable
    public Result getResult() {
        return result;
    }

    public Map<String, Object> getData() {
        return data;
    }

    public Map<String, Object> getState() {
        return state;
    }

    @Override
    public String toString() {
        return new JSONObject(this).toString();
    }

    public String toString(int indent) {
        return new JSONObject(this).toString(indent);
    }

    /**
     * Generates a Response data transfer object from the provided source string.
     * @param source json string to be converted into a response object
     * @return Response created from the provided source json string is invalid.
     */
    public static Response fromJSON(String source){
        JSONObject json = new JSONObject(source);  // convert request string to json object

        Builder builder = new Builder(
                Result.valueOf(json.getString("result")).equals(Result.OK))
                .data(json.getJSONObject("data").toMap());

        try {
            return builder.state(json.getJSONObject("state").toMap()).build();
        } catch (JSONException exception) {
            return builder.build();
        }
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Response response = (Response) o;
        return result == response.result && Objects.equals(data, response.data) && Objects.equals(state, response.state);
    }

    @Override
    public int hashCode() {
        return Objects.hash(result, data, state);
    }

    public static final class Builder {
        private final Result result;
        private Map<String, Object> data;
        private Map<String, Object> state;

        public Builder(boolean success) {
            this.result = success? Result.OK : Result.ERROR;
        }

        public Builder data(Map<String, Object> data) {
            this.data = data;
            return this;
        }

        public Builder state(Map<String, Object> state) {
            this.state = state;
            return this;
        }

        public Response build() {
            return new Response(this);
        }
    }

    public static class InvalidSyntaxException extends Exception {
        public InvalidSyntaxException(String message) {
            super(message);
        }
    }
}
