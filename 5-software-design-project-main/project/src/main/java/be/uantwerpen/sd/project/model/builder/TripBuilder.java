package be.uantwerpen.sd.project.model.builder;

import be.uantwerpen.sd.project.model.Trip;

public abstract class TripBuilder {
    protected Trip trip;

    public TripBuilder() {
        trip = new Trip();
    }

    public abstract void buildDestination();

    public abstract void buildAccommodation();

    public abstract void buildActivities();

    public Trip build(){
        Trip result = trip;
        trip = new Trip(); // na elke build een nieuwe Trip klaarzetten
        return result;
    }

}