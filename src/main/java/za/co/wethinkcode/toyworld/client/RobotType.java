package za.co.wethinkcode.toyworld.client;

public enum RobotType {
    machineGun("machinegun",6,7),
    sniper("sniper",2,9),
    pistol("pistol",5,5),
    ;
    private final String name;
    private final int shield;

    private final int shots;
//    {
//        "command": "launch",
//        "arguments": ["sniper", 5, 5]
//    }

    RobotType(String name, int shield, int shots) {
        this.name = name;
        this.shield = shield;
        this.shots = shots;
    }

    public String getName() {
        return name;
    }

    public int getShield() {
        return shield;
    }

    public int getShots() {
        return shots;
    }

}
