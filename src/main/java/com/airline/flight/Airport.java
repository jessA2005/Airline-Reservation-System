package com.airline.flight;

public class Airport {
    private String airportCode;
    private String name;
    private String city;
    private String country;

    public Airport(String airportCode, String name, String city, String country) {
        setAirportCode(airportCode);
        setName(name);
        setCity(city);
        setCountry(country);
    }

    public String getAirportCode() {
        return airportCode;
    }

    public void setAirportCode(String airportCode) {
        if (airportCode == null || airportCode.trim().isEmpty()) {
            throw new IllegalArgumentException("Airport code cannot be null or empty.");
        }
        this.airportCode = airportCode;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Airport name cannot be null or empty.");
        }
        String normalizedName = name.trim();
        if (normalizedName.codePoints().noneMatch(Character::isLetter)) {
            throw new IllegalArgumentException("Airport name must contain at least one letter.");
        }
        this.name = normalizedName;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        if (city == null || city.trim().isEmpty()) {
            throw new IllegalArgumentException("Airport city cannot be null or empty.");
        }
        String normalizedCity = city.trim().replaceAll("\\s+", " ");
        if (normalizedCity.codePoints().noneMatch(Character::isLetter)) {
            throw new IllegalArgumentException("Airport city must contain at least one letter.");
        }
        this.city = normalizedCity;
    }

    public String getCountry() {
        return country;
    }

    public void setCountry(String country) {
        if (country == null || country.trim().isEmpty()) {
            throw new IllegalArgumentException("Airport country cannot be null or empty.");
        }
        String normalizedCountry = country.trim().replaceAll("\\s+", " ");
        if (normalizedCountry.codePoints().noneMatch(Character::isLetter)) {
            throw new IllegalArgumentException("Airport country must contain at least one letter.");
        }
        this.country = normalizeCountry(normalizedCountry);
    }

    private String normalizeCountry(String country) {
        return switch (country.toLowerCase(java.util.Locale.ROOT)) {
            case "egy", "eg", "egypt" -> "Egypt";
            case "uae", "united arab emirates" -> "United Arab Emirates";
            case "usa", "us", "united states", "united states of america" -> "United States";
            case "uk", "gb", "united kingdom" -> "United Kingdom";
            default -> country;
        };
    }

    /** Legacy console presentation; remove after callers render airport fields in the UI. */
    @Deprecated
    public void displayInfo() {
        System.out.println("Airport: " + name + " (" + airportCode + ") - " + city + ", " + country);
    }

    @Override
    public String toString() {
        return name + " (" + airportCode + ")";
    }
}
