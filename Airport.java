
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

  
    public Airport(String name, String city) {
        this.name = name;
        this.city = city;
    }

   
    
    public String getName() {
        return name;
    }

 
    public String getCity() {
        return city;
    }

    
    public String getIata() {
        return iata;
    }

    
    public String getIcao() {
        return icao;
    }

   
    @Override
    public String toString() {
        return name + " (" + city + ") [" + iata + "/" + icao + "]";
    }
}
