/**
 * Represents a single airport and stores its main identifying details:
 *  - full name of the airport
 *  - the city (municipality) where it is located
 *  - IATA code (3 letters, e.g. "LAX")
 *  - ICAO code (4 letters, e.g. "KLAX")
 *
 * This class is mainly used by AirportUtils and Prettifier to
 * replace airport codes (like #LAX or ##KLAX) with readable names.
 */
public class Airport {

    // =====================
    // Fields / Attributes
    // =====================

    /** The official name of the airport (e.g. "Los Angeles International Airport") */
    String name;

    /** The city where the airport is located (e.g. "Los Angeles") */
    String city;

    /** The 3-letter IATA airport code (e.g. "LAX") */
    String iata;

    /** The 4-letter ICAO airport code (e.g. "KLAX") */
    String icao;

    // =====================
    // Constructors
    // =====================

    /**
     * Main constructor – used when full airport information is available.
     *
     * @param name  Full airport name
     * @param city  City or municipality
     * @param iata  IATA code (3-letter)
     * @param icao  ICAO code (4-letter)
     */
    public Airport(String name, String city, String iata, String icao) {
        this.name = name;
        this.city = city;
        this.iata = iata;
        this.icao = icao;
    }

    /**
     * Secondary constructor – used in simpler test cases where
     * only name and city are known (no codes provided).
     *
     * @param name  Full airport name
     * @param city  City or municipality
     */
    public Airport(String name, String city) {
        this.name = name;
        this.city = city;
    }

    // =====================
    // Getters (optional)
    // =====================
    // If other classes like AirportReplacer use getters (airport.getName(), etc.),
    // you may want to explicitly include them.

    /**
     * Returns the airport’s name.
     */
    public String getName() {
        return name;
    }

    /**
     * Returns the city where the airport is located.
     */
    public String getCity() {
        return city;
    }

    /**
     * Returns the IATA code (3-letter).
     */
    public String getIata() {
        return iata;
    }

    /**
     * Returns the ICAO code (4-letter).
     */
    public String getIcao() {
        return icao;
    }

    // =====================
    // Optional: toString()
    // =====================

    /**
     * Returns a readable string representation of the airport.
     * Useful for debugging or logging purposes.
     */
    @Override
    public String toString() {
        return name + " (" + city + ") [" + iata + "/" + icao + "]";
    }
}
