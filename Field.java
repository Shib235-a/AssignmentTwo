import java.util.*;

/**
 * Represent a rectangular grid of field positions.
 * Each position is able to store a single animal/object.
 * 
 * @author David J. Barnes and Michael Kölling
 * @version 7.0
 */
public class Field
{
    // A random number generator for providing random locations.
    private static final Random rand = Randomizer.getRandom();
    
    // The dimensions of the field.
    private final int depth, width;
    // Animals mapped by location.
    private final Map<Location, Animal> field = new HashMap<>();
    // Plants mapped by location
    private final Map<Location, Plant> plantField = new HashMap<>();
    // The animals.
    private final List<Animal> animals = new ArrayList<>();
    // The plants.
    private final List<Plant> plants = new ArrayList<>();

    /**
     * Represent a field of the given dimensions.
     * @param depth The depth of the field.
     * @param width The width of the field.
     */
    public Field(int depth, int width)
    {
        this.depth = depth;
        this.width = width;
    }

    /**
     * Place an animal at the given location.
     * If there is already an animal at the location it will
     * be lost.
     * @param anAnimal The animal to be placed.
     * @param location Where to place the animal.
     */
    public void placeAnimal(Animal anAnimal, Location location)
    {
        assert location != null;
        Object other = field.get(location);
        if(other != null) {
            animals.remove(other);
        }
        field.put(location, anAnimal);
        animals.add(anAnimal);
    }
    
    /**
     * Return the animal at the given location, if any.
     * @param location Where in the field.
     * @return The animal at the given location, or null if there is none.
     */
    public Animal getAnimalAt(Location location)
    {
        return field.get(location);
    }
    
    /**
     * Place an plant at the given location.
     * If there is already an plant at the location it will
     * be lost.
     * @param aPlant The animal to be placed.
     * @param location Where to place the animal.
     */
    public void placePlant(Plant aPlant, Location location)
    {
        assert location != null;
        Object other = plantField.get(location);
        if(other!=null) {
            plants.remove(other);
        }
        plantField.put(location, aPlant);
        plants.add(aPlant);
    }
    
    /**
     * Return the plant at the given location, if any.
     * @param location Where in the field.
     * @return The plant at the given location, or null if there is none.
     */
    public Plant getPlantAt(Location location)
    {
        return plantField.get(location);
    }
    

    /**
     * Get a shuffled list of the free adjacent locations.
     * @param location Get locations adjacent to this.
     * @return A list of free adjacent locations.
     */
    public List<Location> getFreeAdjacentLocations(Location location)
    {
        List<Location> free = new LinkedList<>();
        List<Location> adjacent = getAdjacentLocations(location);
        for(Location next : adjacent) {
            Animal anObject = field.get(next);
            if(anObject == null) {
                free.add(next);
            }
            else if(anObject instanceof Animal anAnimal) {
                if (!anAnimal.isAlive()){
                    free.add(next);
                }
            }
        }
        return free;
    }
    
    /**
     * Get a shuffled list of free adjacent locations in the plant field.
     * @param location Get locations adjacent to this.
     * @return A list of free adjacent locations in the plant field.
     */
    public List<Location> getFreeAdjacentPlantLocations(Location location)
    {
        List<Location> free = new LinkedList<>();
        List<Location> adjacent = getAdjacentLocations(location);
        for(Location next : adjacent) {
            Plant anObject = plantField.get(next);
            if(anObject == null) {
                free.add(next);
            }
            else if(anObject instanceof Plant aPlant) {
                if (aPlant.tooOld()){
                    free.add(next);
                }
            }
        }
        return free;
    }

    /**
     * Return a shuffled list of locations adjacent to the given one.
     * The list will not include the location itself.
     * All locations will lie within the grid.
     * @param location The location from which to generate adjacencies.
     * @return A list of locations adjacent to that given.
     */
    public List<Location> getAdjacentLocations(Location location)
    {
        // The list of locations to be returned.
        List<Location> locations = new ArrayList<>();
        if(location != null) {
            int row = location.row();
            int col = location.col();
            for(int roffset = -1; roffset <= 1; roffset++) {
                int nextRow = row + roffset;
                if(nextRow >= 0 && nextRow < depth) {
                    for(int coffset = -1; coffset <= 1; coffset++) {
                        int nextCol = col + coffset;
                        // Exclude invalid locations and the original location.
                        if(nextCol >= 0 && nextCol < width && (roffset != 0 || coffset != 0)) {
                            locations.add(new Location(nextRow, nextCol));
                        }
                    }
                }
            }
            
            // Shuffle the list. Several other methods rely on the list
            // being in a random order.
            Collections.shuffle(locations, rand);
        }
        return locations;
    }

    /**
     * Print out the number of animals and plants in the field.
     */
    public void fieldStats()
    {
        int numJaguars = 0, numCrocodiles = 0, numDeer = 0, numSnakes = 0, numMonkeys = 0, numPlants = 0;
        for(Animal anObject : field.values()) {
            if(anObject instanceof Jaguar jaguar) {
                if(jaguar.isAlive()) {
                    numJaguars++;
                }
            }
            else if(anObject instanceof Crocodile crocodile) {
                if(crocodile.isAlive()) {
                    numCrocodiles++;
                }
            }
            else if(anObject instanceof Deer deer) {
                if(deer.isAlive()) {
                    numDeer++;
                }
            }
            else if(anObject instanceof Snake snake) {
                if(snake.isAlive()) {
                    numSnakes++;
                }
            }
            else if(anObject instanceof Monkey monkey) {
                if(monkey.isAlive()) {
                    numMonkeys++;
                }
            }
        }
        for (Plant aPlant: plantField.values()) {
            if (!aPlant.isEaten()) numPlants++;
        }
        System.out.println("Jaguars: " + numJaguars +
                           " Crocodiles: " + numCrocodiles + 
                           " Snakes: " + numSnakes + 
                           " Deer: " + numDeer + 
                           " Monkeys: " + numMonkeys +
                           " Plants: " + numPlants);
    }

    /**
     * Empty the field.
     */
    public void clear()
    {
        field.clear();
    }

    /**
     * Return whether there is at least one prey and one predator in the field.
     * @return true if there is at least one prey and one predator in the field.
     */
    public boolean isViable()
    {
        boolean jaguarFound = false;
        boolean crocodileFound = false;
        boolean snakeFound = false;
        boolean deerFound = false;
        boolean monkeyFound = false;
        Iterator<Animal> it = animals.iterator();
        while(it.hasNext() && ! (jaguarFound && crocodileFound && snakeFound && deerFound && monkeyFound)) {
            Animal anObject = it.next();
            if(anObject instanceof Jaguar jaguar) {
                if(jaguar.isAlive()) {
                    jaguarFound = true;
                }
            }
            else if(anObject instanceof Crocodile crocodile) {
                if(crocodile.isAlive()) {
                    crocodileFound = true;
                }
            }
            else if(anObject instanceof Deer deer) {
                if(deer.isAlive()) {
                    deerFound = true;
                }
            }
            else if(anObject instanceof Snake snake) {
                if(snake.isAlive()) {
                    snakeFound = true;
                }
            }
            else if(anObject instanceof Monkey monkey) {
                if(monkey.isAlive()) {
                    monkeyFound = true;
                }
            }
        }
        return (jaguarFound || crocodileFound || snakeFound) && (deerFound || monkeyFound);
    }
    
    /**
     * Get the list of animals.
     */
    public List<Animal> getAnimals()
    {
        return animals;
    }
    
    /**
     * @return the list of plants.
     */
    public List<Plant> getPlants()
    {
        return plants;
    }

    /**
     * Return the depth of the field.
     * @return The depth of the field.
     */
    public int getDepth()
    {
        return depth;
    }
    
    /**
     * Return the width of the field.
     * @return The width of the field.
     */
    public int getWidth()
    {
        return width;
    }
    
}
