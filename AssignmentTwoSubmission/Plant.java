import java.util.List;
import java.util.Random;
import java.util.Iterator;
/**
 * Write a description of class Grass here.
 *
 * @author (your name)
 * @version (a version number or a date)
 */
public class Plant extends Entity
{
    // Shared random number generator.
    private static final Random rand = Randomizer.getRandom();
    // Maximum age of a plant before it dies.
    private static final int MAX_AGE = 20;
    // The probability that a plant will grow into other cells.
    private static final double PLANT_GROW_PROBABILITY = 0.40;
    // The number of new plants which can be created from the previous one.
    private static final int MAX_SEEDS = 3;
    
    // The plant's age.
    private int age;
    // Variable signalling whether the plant has been eaten or not.
    private boolean eaten;
    
    
    /**
     * Create a Plant.
     * Plants are created with age = 0.
     * 
     * @param location The location within the field.
     */
    public Plant(Location location){
        super(location);
    }
    
    /**
     * The plant stays in place. 
     * Increment the age of the plant. 
     * If the plant is too old or has been eaten, do not copy it to the new field state.
     * The plant can grow and spread seeds to other cells.
     * @param The current field.
     * @param The next field state.
     */
    public void act(Field field, Field nextFieldState, String weather)
    {
        incrementAge();
        if (!tooOld() && !eaten){
            double growthProbability = PLANT_GROW_PROBABILITY;
            if (weather.equals("Rain")) growthProbability = growthProbability * 2;
            if (weather.equals("Drought")) growthProbability = growthProbability * 0.7;
            if (rand.nextDouble() <= growthProbability) {
                List<Location> freeLocations = nextFieldState.getFreeAdjacentPlantLocations(getLocation());
                int seeds = rand.nextInt(MAX_SEEDS) + 1;
                for (int b = 0; b < seeds && !freeLocations.isEmpty(); b++) {
                    Location loc = freeLocations.remove(0);
                    Plant newPlant = new Plant(loc);
                    nextFieldState.placePlant(newPlant, loc);
                }
            }
            nextFieldState.placePlant(this, getLocation());
        }
    }
    
    @Override
    public String toString() {
        return "Plant{" +
                "age=" + age +
                ", eaten=" + isEaten() +
                '}';
    }
    
    /**
     * Set eaten signal to true.
     */
    public void setEaten()
    {
        eaten = true;
    }
    
    /**
     * @return the age of the plant.
     */
    public int getAge(){
        return age;
    }
    
    /**
     * Increase the age of the plant by 1.
     */
    public void incrementAge(){
        age++;
    }
    
    /**
     * @return true if the plant's age exceeds the maximum age and false otherwise.
     */
    public boolean tooOld(){
        return age > MAX_AGE;
    }
    
    /**
     * Returns true if the plant has been eaten.
     * @returns eaten
     */
    public boolean isEaten(){
        return eaten;
    }
}