package be.uantwerpen.sd.project.model.builder;

import be.uantwerpen.sd.project.model.Trip;

// Abstract builder (Builder pattern): defines the steps to assemble a Trip.
public abstract class TripBuilder {
    protected Trip trip;

    // Starts with an empty trip.
    public TripBuilder() {
        trip = new Trip();
    }

    // Fills in the general trip details.
    public abstract void buildDestination();

    // Adds the accommodation.
    public abstract void buildAccommodation();

    // Adds the activities.
    public abstract void buildActivities();

    // Returns the finished trip and prepares a new one for the next build.
    public Trip build(){
        Trip result = trip;
        trip = new Trip();
        return result;
    }

}