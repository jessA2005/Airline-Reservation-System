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
        String normalizedCode = airportCode.trim().toUpperCase(java.util.Locale.ROOT);
        if (!normalizedCode.matches("[A-Z]{3}")) {
            throw new IllegalArgumentException("Airport code must be exactly 3 letters.");
        }
        this.airportCode = normalizedCode;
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
        this.city = LocationNormalizer.normalizeCity(city);
    }

    public String getCountry() {
        return country;
    }

    public void setCountry(String country) {
        this.country = LocationNormalizer.normalizeCountry(country);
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
