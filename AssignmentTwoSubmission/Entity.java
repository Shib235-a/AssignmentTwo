
/**
 * Write a description of class Entity here.
 *
 * @author (your name)
 * @version (a version number or a date)
 */
public abstract class Entity
{
    // Location of this entity
    private Location location;

    /**
     * Create Entity.
     * @param location the Location in the field.
     */
    public Entity(Location location)
    {
        this.location = location;
    }

    /**
     * Return the entity's location.
     * @return The entity's location.
     */
    public Location getLocation()
    {
        return this.location;
    }
    
    /**
     * Set the entity's location.
     * @param location The new location.
     */
    protected void setLocation(Location location)
    {
        this.location = location;
    }
}