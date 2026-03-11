import java.util.List;
import java.util.ArrayList;
import java.util.Random;
import java.util.Collections;
/**
 * Write a description of class Weather here.
 *
 * @author (your name)
 * @version (a version number or a date)
 */
public class Weather
{
    // List of all possible weather types
    private static final List<String> weatherTypes = new ArrayList<>();
    // The current weather
    private String weather;
    
    // A random number generator
    private static final Random rand = Randomizer.getRandom();

    /**
     * Add the possible weather types to the list.
     * Select  a weather randomly.
     */
    public Weather()
    {
        weatherTypes.add("Rain");
        weatherTypes.add("Drought");
        weatherTypes.add("Sunny");
        Collections.shuffle(weatherTypes,rand);
        weather = weatherTypes.get(0);
    }

    /**
     * @return the current weather
     */
    public String getWeather()
    {
        return weather;
    }
    
    /**
     * Shuffle weather
     */
    public void changeWeather()
    {
        Collections.shuffle(weatherTypes, rand);
        weather = weatherTypes.get(0);
    }
    
}