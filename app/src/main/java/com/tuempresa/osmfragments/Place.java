package com.tuempresa.osmfragments;


public class Place {
    public final String title;
    public final String description;
    public final double latitude;
    public final double longitude;

    public Place(String title, String description, double latitude, double longitude) {
        this.title = title;
        this.description = description;
        this.latitude = latitude;
        this.longitude = longitude;
    }
}

