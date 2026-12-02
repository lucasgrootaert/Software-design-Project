package be.uantwerpen.sd.project.model.builder;

import be.uantwerpen.sd.project.model.Trip;

public abstract class TripBuilder {

    public abstract void buildDestination();

    public abstract void buildAccommodation();

    public abstract void buildActivities();

    abstract Trip build();

}