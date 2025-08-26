package za.co.wethinkcode.toyworld.interfaces;

public interface Damageable {
    /**
     * Decreases the amount of damage the object can take before its destroyed.
     * @throws NoMoreShieldsException exception when shields are down.
     */
    void takeDamage() throws NoMoreShieldsException;

    /**
     * Increments the amount of damage an object can take by a specified amount.
     * @param shieldsToRepair number to increment shields by
     */
    void repair(int shieldsToRepair);

    class NoMoreShieldsException extends Exception {
        public NoMoreShieldsException(){
            super("Out of shields");
        }
    }
}
