import java.util.Random;
/**
 * Common elements of foxes and rabbits.
 *
 * @author David J. Barnes and Michael Kölling
 * @version 7.0
 */
public abstract class Animal extends Entity
{
    // Whether the animal is alive or not.
    private boolean alive;
    // Whether the animal is infected or not
    private boolean infected;
    // The animal's sex
    private String sex;
    // The time that the animal has been infected for
    private int infectionTime;
    
    // Chance of an animal being born infected.
    private static final double INFECTED_PROBABILITY = 0.001;
    // Random number generator
    private static final Random rand = Randomizer.getRandom();

    /**
     * Constructor for objects of class Animal.
     * @param location The animal's location.
     */
    public Animal(Location location)
    {
        super(location);
        this.alive = true;
        sex = rand.nextBoolean() ? "Male" : "Female";
        if (rand.nextDouble() < INFECTED_PROBABILITY) {
            setInfected();
        }
    }
    
    /**
     * Act.
     * @param currentField The current state of the field.
     * @param nextFieldState The new state being built.
     */
    abstract public void act(Field currentField, Field nextFieldState, boolean isNight);
    
    /**
     * Check whether the animal is alive or not.
     * @return true if the animal is still alive.
     */
    public boolean isAlive()
    {
        return alive;
    }

    /**
     * Indicate that the animal is no longer alive.
     */
    protected void setDead()
    {
        alive = false;
        setLocation(null);
    }
    
    /**
     * Infect the animal.
     */
    protected void setInfected()
    {
        infected = true;
    }
    
    /**
     * Returns whether the animal is infected or not.
     * @return true if the animal is infected.
     */
    protected boolean isInfected()
    {
        return infected;
    }
    
    /**
     * @return the sex of the animal.
     */
    protected String getSex(){
        return sex;
    }
    
    /**
     * @return the time that the animal has been infected for
     */
    protected int getInfectionTime(){
        return infectionTime;
    }
    
    /**
     * Increment the time infected.
     */
    protected void incrementInfectionTime(){
        infectionTime++;
    }
}
