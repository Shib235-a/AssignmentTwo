
/**
 * Write a description of class Clock here.
 *
 * @author (your name)
 * @version (a version number or a date)
 */
public class Clock
{
    
    private static final int NUM_MINUTES_PER_STEP = 30;
    
    /**
     * Constructor for objects of class Clock
     */
    public Clock()
    {}
    
    public int getMinute(int steps){
        return (steps * NUM_MINUTES_PER_STEP) % 60;
    }
    
    public int getHour(int steps){
        return (steps * NUM_MINUTES_PER_STEP / 60) % 24;
    }
    
    public boolean isNight(int steps){
        int hour = getHour(steps);
        return hour >= 18 || hour < 6;
    }
}