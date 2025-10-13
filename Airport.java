public class Airport {
    String name;
    String city;
    String iata;
    String icao;

    public Airport(String name, String city, String iata, String icao) {
        this.name = name;
        this.city = city;
        this.iata = iata;
        this.icao = icao;
    }

    // olemasolev 2-arg konstruktor
    public Airport(String name, String city) {
        this.name = name;
        this.city = city;
    }
}
