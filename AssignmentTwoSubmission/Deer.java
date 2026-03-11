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
    private static final int MAX_AGE = 50;
    // The likelihood of a deer breeding.
    private static final double BREEDING_PROBABILITY = 0.40;
    // The maximum number of births.
    private static final int MAX_LITTER_SIZE = 2;
    // A shared random number generator to control breeding.
    private static final Random rand = Randomizer.getRandom();
    // An indicator of whether the monkey is able to move at night or not.
    private static final boolean nocturnal = true;
    // The food value gained by eating one plant.
    private static final int PLANT_FOOD_VALUE = 30;
    // The probability of spreading infection to a given adjacent animal.
    private static final double SPREAD_PROBABILITY = 0.04;
    // The amount of time that a deer can be infected for before death.
    private static final int DISEASE_TIME = 25;
    
    // Individual characteristics (instance fields).
    
    // The deer's age.
    private int age;
    // The deer's foodlevel.
    private int foodLevel;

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
        if(randomAge) {
            age = rand.nextInt(MAX_AGE);
        }
        foodLevel = rand.nextInt(PLANT_FOOD_VALUE);
    }
    
    /**
     * This is what the Deer does most of the time - it runs 
     * around. Sometimes it will breed or die of old age, hunger or disease.
     * Will look for food in neighbouring cells.
     * @param currentField The field occupied.
     * @param nextFieldState The updated field.
     */
    public void act(Field currentField, Field nextFieldState, boolean isNight)
    {
        Location nextLocation = getLocation();
        if (!(isNight && !nocturnal)){
            incrementAge();
            incrementHunger();
            incrementDisease(currentField);
            if(isAlive()) {
                List<Location> freeLocations =
                        nextFieldState.getFreeAdjacentLocations(getLocation());
                List<Location> adjLocations = currentField.getAdjacentLocations(getLocation());
                if(! freeLocations.isEmpty()) {
                    giveBirth(nextFieldState, freeLocations, adjLocations, currentField);
                }
                // Move towards a source of food if found.
                nextLocation = findFood(currentField);
                if(nextLocation == null && ! freeLocations.isEmpty()) {
                    // No food found - try to move to a free location.
                    nextLocation = freeLocations.remove(0);
                }
                // See if it was possible to move.
                if(nextLocation != null) {
                    setLocation(nextLocation);
                    nextFieldState.placeAnimal(this, nextLocation);
                }
                else {
                    // Overcrowding.
                    setDead();
                }
            }
        }
        else{
        setLocation(nextLocation);
        nextFieldState.placeAnimal(this,nextLocation);}
    }

    @Override
    public String toString() {
        return "Deer{" +
                "age=" + age +
                ", alive=" + isAlive() +
                ", location=" + getLocation() +
                ", foodLevel=" + foodLevel +
                ", sex=" + getSex() +
                ", infected=" + isInfected() +
                ", infectionTime=" + getInfectionTime() +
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
     * Make this deer more hungry. This could result in the deer's death.
     */
    private void incrementHunger()
    {
        foodLevel--;
        if(foodLevel <= 0) {
            setDead();
        }
    }
    
    /**
     * Look for plants adjacent to the current location.
     * Only the first plant is eaten.
     * @param field The field currently occupied.
     * @return Where food was found, or null if it wasn't.
     */
    private Location findFood(Field field)
    {
        List<Location> adjacent = field.getAdjacentLocations(getLocation());
        Iterator<Location> it = adjacent.iterator();
        Location foodLocation = null;
        while(foodLocation == null && it.hasNext()) {
            Location loc = it.next();
            Plant plant = field.getPlantAt(loc);
            if(plant != null && !plant.isEaten()) {
                foodLevel = PLANT_FOOD_VALUE;
                foodLocation = loc;
                plant.setEaten();
            }
        }
        return foodLocation;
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
     * There must also be a mate in the adjacent cells for the monkey to breed.
     * Checks adjacent locations for a deer of the opposite sex.
     * @return true if the deer can breed, false otherwise.
     */
    private boolean canBreed(List<Location> adjLocations, Field currentField)
    {
        boolean mateFound = false;
        Iterator<Location> it = adjLocations.iterator();
        while (!mateFound && it.hasNext()){
            Location loc = it.next();
            Animal obj = currentField.getAnimalAt(loc);
            if (obj instanceof Deer deer){
                if (!getSex().equals(deer.getSex())){
                    mateFound = true;
                }
            }
        }
        return age >= BREEDING_AGE && mateFound;
    }
    
    
    /**
     * If not infected return.
     * Increment the time infected.
     * Spread the infection to neighbouring animals.
     * If the time infected exceeds the limit, the monkey dies.
     * @param The current field.
     */
    private void incrementDisease(Field field){
        if (!isInfected()) return;
        
        incrementInfectionTime();
        spreadInfection(field);
        
        if (getInfectionTime() > DISEASE_TIME) {
            setDead();
        }
        
    }
    
    /**
     * Loop through each adjacent location.
     * If there is an animal in the location that is not infected,
     * there is a small chance of spreading the infection to that animal.
     * @param The current field.
     */
    private void spreadInfection(Field field)
    {
        List<Location> adjLocations = field.getAdjacentLocations(getLocation());
        
        for (Location location : adjLocations){
            Animal other = field.getAnimalAt(location);
            
            if (other!= null && !other.isInfected() && rand.nextDouble() < SPREAD_PROBABILITY){
                other.setInfected();
            }
        }
    }
}