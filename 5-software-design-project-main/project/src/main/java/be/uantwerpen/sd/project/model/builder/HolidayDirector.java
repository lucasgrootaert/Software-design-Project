package be.uantwerpen.sd.project.model.builder;

import be.uantwerpen.sd.project.model.Trip;

// Director (Builder pattern): decides the order of the building steps.
public class HolidayDirector {


    // Runs all steps of the builder and returns the finished trip.
    public Trip construct(TripBuilder builder) {
        builder.buildDestination();
        builder.buildAccommodation();
        builder.buildActivities();
        return builder.build();
    }
}