package com.library;

public class Author {
    private String fullName;
    private String country;
    
    public Author(String fullName, String country) {
        this.fullName = fullName;
        this.country = country;
    }
    
    public String getFullName() {
        return fullName;
    }
    
    public void setFullName(String fullName) {
        this.fullName = fullName;
    }
    
    public String getCountry() {
        return country;
    }
    
    public void setCountry(String country) {
        this.country = country;
    }
    
    @Override
    public String toString() {
        return "Author{fullName='" + fullName + "', country='" + country + "'}";
    }
}

