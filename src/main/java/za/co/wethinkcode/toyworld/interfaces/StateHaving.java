package za.co.wethinkcode.toyworld.interfaces;

import org.json.JSONObject;

public interface StateHaving {
    /**
     * @return JSONObject containing the current state of the object.
     */
    JSONObject getState();
}
