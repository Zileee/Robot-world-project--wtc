package za.co.wethinkcode.toyworld.interfaces;

public interface Shooting extends Directional, Positional {
    /**
     * Increments the objects attack ammunition by the specified amount.
     * @param shotsToReload number to increment ammunition by.
     */
    void reload(int shotsToReload);

    /**
     * Attempts to fire projectile at an object in order to destroy it.
     * @throws EmptyMagazineException if no projectiles left.
     */
    void shoot()throws EmptyMagazineException;

    class EmptyMagazineException extends Exception{
        public EmptyMagazineException(){
            super("No more shots left");
        }
    }
}
