package be.uantwerpen.sd.project.model.builder;

import be.uantwerpen.sd.project.model.Trip;

public abstract class TripBuilder {

    protected Trip trip;

    public void createNewTrip() {
        // TODO
    }

    public abstract void buildDestination();

    public abstract void buildAccommodation();

    public abstract void buildActivities();

    public Trip getTrip() {
        // TODO
        return null;
    }
}
