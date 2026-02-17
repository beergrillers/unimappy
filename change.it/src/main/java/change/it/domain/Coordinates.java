package change.it.domain;

/**
 * Represents geographic coordinates with latitude and longitude.
 */
public class Coordinates {
    private double latitude;
    private double longitude;

    /**
     * Returns the latitude value.
     * 
     * @return latitude
     */
    public double getLatitude() {
        return latitude;
    }

    /**
     * Sets the latitude value.
     * 
     * @param latitude latitude to set
     */
    public void setLatitude(double latitude) {
        this.latitude = latitude;
    }

    /**
     * Returns the longitude value.
     * 
     * @return longitude
     */
    public double getLongitude() {
        return longitude;
    }

    /**
     * Sets the longitude value.
     * 
     * @param longitude longitude to set
     */
    public void setLongitude(double longitude) {
        this.longitude = longitude;
    }
}
