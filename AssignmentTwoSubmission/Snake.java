import java.util.List;
import java.util.Iterator;
import java.util.Random;

/**
 * A simple model of a Snake.
 * Snakees age, move, eat rabbits, and die.
 * 
 * @author David J. Barnes and Michael Kölling
 * @version 7.1
 */
public class Snake extends Animal
{
    // Characteristics shared by all Snakes (class variables).
    // The age at which a Snake can start to breed.
    private static final int BREEDING_AGE = 6;
    // The age to which a Snake can live.
    private static final int MAX_AGE = 450;
    // The likelihood of a Snake breeding.
    private static final double BREEDING_PROBABILITY = 0.15;
    // The maximum number of births.
    private static final int MAX_LITTER_SIZE = 2;
    // The food value of a single deer.
    private static final int DEER_FOOD_VALUE = 15;
    // The food value of a single monkey.
    private static final int MONKEY_FOOD_VALUE = 13;
    // A shared random number generator to control breeding.
    private static final Random rand = Randomizer.getRandom();
    // An indicator of whether the snake is able to move at night or not.
    private static final boolean nocturnal = true;
    // The probability of spreading infection to a given adjacent animal.
    private static final double SPREAD_PROBABILITY = 0.03;
    // The amount of time that a snake can be infected for before death.
    private static final int DISEASE_TIME = 70;
    
    // Individual characteristics (instance fields).

    // The Snake's age.
    private int age;
    // The Snake's food level, which is increased by eating rabbits.
    private int foodLevel;
    /**
     * Create a Snake. A Snake can be created as a new born (age zero
     * and not hungry) or with a random age and food level.
     * 
     * @param randomAge If true, the Snake will have random age and hunger level.
     * @param location The location within the field.
     */
    public Snake(boolean randomAge, Location location)
    {
        super(location);
        if(randomAge) {
            age = rand.nextInt(MAX_AGE);
        }
        else {
            age = 0;
        }
        foodLevel = rand.nextInt(DEER_FOOD_VALUE);
    }
    
    /**
     * This is what the Snake does most of the time: it hunts for
     * rabbits. In the process, it might breed, die of hunger, die from infection, eaten
     * or die of old age.
     * @param currentField The field currently occupied.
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
        return "Snake{" +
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
     * Increase the age. This could result in the Snake's death.
     */
    private void incrementAge()
    {
        age++;
        if(age > MAX_AGE) {
            setDead();
        }
    }
    
    /**
     * Make this Snake more hungry. This could result in the Snake's death.
     */
    private void incrementHunger()
    {
        foodLevel--;
        if(foodLevel <= 0) {
            setDead();
        }
    }
    
    /**
     * Look for mokney and deer adjacent to the current location.
     * Only the first live monkey/deer is eaten.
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
            Animal obj = field.getAnimalAt(loc);
            if(obj instanceof Deer deer) {
                if(deer.isAlive()) {
                    deer.setDead();
                    foodLevel = DEER_FOOD_VALUE;
                    foodLocation = loc;
                }
            }
            else if(obj instanceof Monkey monkey) {
                if(monkey.isAlive()) {
                    monkey.setDead();
                    foodLevel = MONKEY_FOOD_VALUE;
                    foodLocation = loc;
                }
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
                Snake young = new Snake(false, loc);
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
     * A Snake can breed if it has reached the breeding age.
     * There must also be a mate in the adjacent cells for the snake to breed.
     * Checks adjacent locations for a snake of the opposite sex.
     * @return true if the snake can breed, false otherwise.
     */
    private boolean canBreed(List<Location> adjLocations, Field currentField)
    {
        boolean mateFound = false;
        Iterator<Location> it = adjLocations.iterator();
        while (!mateFound && it.hasNext()){
            Location loc = it.next();
            Animal obj = currentField.getAnimalAt(loc);
            if (obj instanceof Snake snake){
                if (!getSex().equals(snake.getSex())){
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
     * If the time infected exceeds the limit, the snake dies.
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

