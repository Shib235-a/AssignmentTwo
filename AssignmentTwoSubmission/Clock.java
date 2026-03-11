
/**
 * Write a description of class Clock here.
 *
 * @author (your name)
 * @version (a version number or a date)
 */
public class Clock
{
    // The number of minutes that pass each step
    private static final int NUM_MINUTES_PER_STEP = 30;
    
    /**
     * Create Clock.
     */
    public Clock()
    {}
    
    /**
     * @return the minute of time the simulation is in.
     */
    public int getMinute(int steps){
        return (steps * NUM_MINUTES_PER_STEP) % 60;
    }
    
    /**
     * @return the hour the simulation is in.
     */
    public int getHour(int steps){
        return (steps * NUM_MINUTES_PER_STEP / 60) % 24;
    }
    
    /**
     * Indicate if it is night time.
     * Night time is 23:00 to 6:00.
     * @return true if night time.
     */
    public boolean isNight(int steps){
        int hour = getHour(steps);
        return hour >= 23 || hour < 6;
    }
}