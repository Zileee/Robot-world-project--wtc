package za.co.wethinkcode.toyworld.robotworld;

import org.json.JSONObject;

public class Robot implements IRobot{
    private String name;
    private States status = States.NORMAL;


    public Robot(String name){
        this.name = name;
    }
    @Override
    public String getName() {
        return name;
    }

    @Override
    public void setName(String name) {
        this.name = name;
    }

    public void setStatus(States status) {
        this.status = status;
    }

    @Override
    public States getStatus() {
        return status;
    }

    @Override
    public JSONObject getState() {
        return new JSONObject()
                .put("status",this.status.name());
    }
}
