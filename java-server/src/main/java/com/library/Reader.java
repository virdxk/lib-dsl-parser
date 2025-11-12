package com.library;

public class Reader {
    private String fullName;
    private String email;
    
    public Reader(String fullName, String email) {
        this.fullName = fullName;
        this.email = email;
    }
    
    public String getFullName() {
        return fullName;
    }
    
    public void setFullName(String fullName) {
        this.fullName = fullName;
    }
    
    public String getEmail() {
        return email;
    }
    
    public void setEmail(String email) {
        this.email = email;
    }
    
    @Override
    public String toString() {
        return "Reader{fullName='" + fullName + "', email='" + email + "'}";
    }
}

