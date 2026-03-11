import java.util.List;
import java.util.Iterator;
import java.util.Random;

/**
 * A simple model of a Crocodile.
 * Crocodilees age, move, eat rabbits, and die.
 * 
 * @author David J. Barnes and Michael Kölling
 * @version 7.1
 */
public class Crocodile extends Animal
{
    // Characteristics shared by all Crocodiles (class variables).
    // The age at which a Crocodile can start to breed.
    private static final int BREEDING_AGE = 8;
    // The age to which a Crocodile can live.
    private static final int MAX_AGE = 350;
    // The likelihood of a Crocodile breeding.
    private static final double BREEDING_PROBABILITY = 0.13;
    // The maximum number of births.
    private static final int MAX_LITTER_SIZE = 3;
    // The food value of a single deer.
    private static final int DEER_FOOD_VALUE = 18;
    // The food value of a single monkey.
    private static final int MONKEY_FOOD_VALUE = 22;
    // The food value of a single snake.
    private static final int SNAKE_FOOD_VALUE = 30;
    // A shared random number generator to control breeding.
    private static final Random rand = Randomizer.getRandom();
    // An indicator of whether the crocodile is able to move at night or not.
    private static final boolean nocturnal = false;
    // The probability of spreading infection to a given adjacent animal.
    private static final double SPREAD_PROBABILITY = 0.02;
    // The amount of time that a crocodile can be infected for before death.
    private static final int DISEASE_TIME = 90;
    
    // Individual characteristics (instance fields).

    // The Crocodile's age.
    private int age;
    // The Crocodile's food level, which is increased by eating monkeys, deer and snakes.
    private int foodLevel;

    /**
     * Create a Crocodile. A Crocodile can be created as a new born (age zero
     * and not hungry) or with a random age and food level.
     * 
     * @param randomAge If true, the Crocodile will have random age and hunger level.
     * @param location The location within the field.
     */
    public Crocodile(boolean randomAge, Location location)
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
     * This is what the Crocodile does most of the time: it hunts for
     * rabbits. In the process, it might breed, die of hunger, die from infection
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
        return "Crocodile{" +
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
     * Increase the age. This could result in the Crocodile's death.
     */
    private void incrementAge()
    {
        age++;
        if(age > MAX_AGE) {
            setDead();
        }
    }
    
    /**
     * Make this Crocodile more hungry. This could result in the Crocodile's death.
     */
    private void incrementHunger()
    {
        foodLevel--;
        if(foodLevel <= 0) {
            setDead();
        }
    }
    
    /**
     * Look for prey adjacent to the current location.
     * Only the first live prey is eaten.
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
            Animal object = field.getAnimalAt(loc);
            if(object instanceof Deer deer) {
                if(deer.isAlive()) {
                    deer.setDead();
                    foodLevel = DEER_FOOD_VALUE;
                    foodLocation = loc;
                }
            }
            else if(object instanceof Monkey monkey) {
                if(monkey.isAlive()) {
                    monkey.setDead();
                    foodLevel = MONKEY_FOOD_VALUE;
                    foodLocation = loc;
                }
            }
            else if(object instanceof Snake snake) {
                if(snake.isAlive()) {
                    snake.setDead();
                    foodLevel = SNAKE_FOOD_VALUE;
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
                Crocodile young = new Crocodile(false, loc);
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
     * A Crocodile can breed if it has reached the breeding age.
     * There must also be a mate in the adjacent cells for the Crocodile to breed.
     * Checks adjacent locations for a Crocodile of the opposite sex.
     * @return true if the Crocodile can breed, false otherwise.
     */
    private boolean canBreed(List<Location> adjLocations, Field currentField)
    {
        boolean mateFound = false;
        Iterator<Location> it = adjLocations.iterator();
        while (!mateFound && it.hasNext()){
            Location loc = it.next();
            Animal obj = currentField.getAnimalAt(loc);
            if (obj instanceof Crocodile crocodile){
                if (!getSex().equals(crocodile.getSex())){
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
     * If the time infected exceeds the limit, the crocodile dies.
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
