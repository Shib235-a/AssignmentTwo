import java.util.List;
import java.util.Random;
import java.util.Iterator;
/**
 * Write a description of class Deer here.
 *
 * @author (your name)
 * @version (a version number or a date)
 */
public class Deer extends Animal
{
        // Characteristics shared by all deer (class variables).
    // The age at which a deer can start to breed.
    private static final int BREEDING_AGE = 4;
    // The age to which a deer can live.
    private static final int MAX_AGE = 120;
    // The likelihood of a deer breeding.
    private static final double BREEDING_PROBABILITY = 0.40;
    // The maximum number of births.
    private static final int MAX_LITTER_SIZE = 2;
    // A shared random number generator to control breeding.
    private static final Random rand = Randomizer.getRandom();
    //
    private static final boolean nocturnal = true;
    
    // Individual characteristics (instance fields).
    
    // The deer's age.
    private int age;
    // 
    private String sex;
    //

    /**
     * Create a new Deer. A Deer may be created with age
     * zero (a new born) or with a random age.
     * 
     * @param randomAge If true, the Deer will have a random age.
     * @param location The location within the field.
     */
    public Deer(boolean randomAge, Location location)
    {
        super(location);
        age = 0;
        sex = rand.nextBoolean() ? "Male":"Female";
        if(randomAge) {
            age = rand.nextInt(MAX_AGE);
        }
    }
    
    /**
     * This is what the Deer does most of the time - it runs 
     * around. Sometimes it will breed or die of old age.
     * @param currentField The field occupied.
     * @param nextFieldState The updated field.
     */
    public void act(Field currentField, Field nextFieldState, boolean isNight)
    {
        Location nextLocation = getLocation();
        if (!(isNight && !nocturnal)){
        
            incrementAge();
            if(isAlive()) {
                List<Location> freeLocations = 
                    nextFieldState.getFreeAdjacentLocations(getLocation());
                List<Location> adjLocations = nextFieldState.getAdjacentLocations(getLocation());
                if(!freeLocations.isEmpty()) {
                    giveBirth(nextFieldState, freeLocations,adjLocations, currentField);
                }
                // Try to move into a free location.
                if(! freeLocations.isEmpty()) {
                    nextLocation = freeLocations.get(0);
                    if (nextLocation != null){
                        setLocation(nextLocation);
                        nextFieldState.placeAnimal(this, nextLocation);
                    }
    
                }
                else {
                    // Overcrowding.
                    setDead();
                }
            }
        }
        else{
        if (nextLocation != null){
                        setLocation(nextLocation);
                        nextFieldState.placeAnimal(this, nextLocation);
                    }}
    }

    @Override
    public String toString() {
        return "Deer{" +
                "age=" + age +
                ", alive=" + isAlive() +
                ", location=" + getLocation() +
                ", sex=" + sex +
                '}';
    }

    /**
     * Increase the age.
     * This could result in the deer's death.
     */
    private void incrementAge()
    {
        age++;
        if(age > MAX_AGE) {
            setDead();
        }
    }
    
    /**
     * Check whether or not this deer is to give birth at this step.
     * New births will be made into free adjacent locations.
     * @param freeLocations The locations that are free in the current field.
     */
    private void giveBirth(Field nextFieldState, List<Location> freeLocations, List<Location> adjLocations, Field currentField)
    {
        // New deer are born into adjacent locations.
        // Get a list of adjacent free locations.
        int births = breed(adjLocations, currentField);
        if(births > 0) {
            for (int b = 0; b < births && !freeLocations.isEmpty(); b++) {
                Location loc = freeLocations.remove(0);
                Deer young = new Deer(false, loc);
                nextFieldState.placeAnimal(young, loc);
            }
        }
    }
        
    /**
     * Generate a number representing the number of births,
     * if it can breed.
     * @return The number of births (may be zero).
     */
    private int breed(List<Location> adjLocations, Field currentField)
    {
        int births;
        if(canBreed(adjLocations, currentField) && rand.nextDouble() <= BREEDING_PROBABILITY) {
            births = rand.nextInt(MAX_LITTER_SIZE) + 1;
        }
        else {
            births = 0;
        }
        return births;
    }

    /**
     * A Deer can breed if it has reached the breeding age.
     * @return true if the Deer can breed, false otherwise.
     */
    private boolean canBreed(List<Location> adjLocations, Field currentField)
    {
        boolean mateFound = false;
        Iterator<Location> it = adjLocations.iterator();
        while (!mateFound && it.hasNext()){
            Location loc = it.next();
            Animal animal = currentField.getAnimalAt(loc);
            if (animal instanceof Deer deer){
                if (!sex.equals(deer.getSex())){
                    mateFound = true;
                }
            }
        }
        return age >= BREEDING_AGE && mateFound;
    }
    
    
    private String getSex(){
        return sex;
    }
}