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
    // Characteristics shared by all Crocodilees (class variables).
    // The age at which a Crocodile can start to breed.
    private static final int BREEDING_AGE = 8;
    // The age to which a Crocodile can live.
    private static final int MAX_AGE = 300;
    // The likelihood of a Crocodile breeding.
    private static final double BREEDING_PROBABILITY = 0.08;
    // The maximum number of births.
    private static final int MAX_LITTER_SIZE = 3;
    // The food value of a single deer.
    private static final int DEER_FOOD_VALUE = 18;
    // The food value of a single monkey.
    private static final int MONKEY_FOOD_VALUE = 20;
    // The food value of a single snake.
    private static final int SNAKE_FOOD_VALUE = 22;
    // A shared random number generator to control breeding.
    private static final Random rand = Randomizer.getRandom();
    //
    private static final boolean nocturnal = false;
    
    // Individual characteristics (instance fields).

    // The Crocodile's age.
    private int age;
    // The Crocodile's food level, which is increased by eating rabbits.
    private int foodLevel;
    // 
    private String sex;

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
        sex = rand.nextBoolean() ? "Male" : "Female";
        foodLevel = rand.nextInt(DEER_FOOD_VALUE);
    }
    
    /**
     * This is what the Crocodile does most of the time: it hunts for
     * rabbits. In the process, it might breed, die of hunger,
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
            if(isAlive()) {
                List<Location> freeLocations =
                        nextFieldState.getFreeAdjacentLocations(getLocation());
                List<Location> adjLocations = nextFieldState.getAdjacentLocations(getLocation());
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
     * Look for rabbits adjacent to the current location.
     * Only the first live rabbit is eaten.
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
            Animal animal = field.getAnimalAt(loc);
            if(animal instanceof Deer deer) {
                if(deer.isAlive()) {
                    deer.setDead();
                    foodLevel = DEER_FOOD_VALUE;
                    foodLocation = loc;
                }
            }
            else if(animal instanceof Monkey monkey) {
                if(monkey.isAlive()) {
                    monkey.setDead();
                    foodLevel = MONKEY_FOOD_VALUE;
                    foodLocation = loc;
                }
            }
            else if(animal instanceof Snake snake) {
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
            if (animal instanceof Crocodile crocodile){
                if (!sex.equals(crocodile.getSex())){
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
