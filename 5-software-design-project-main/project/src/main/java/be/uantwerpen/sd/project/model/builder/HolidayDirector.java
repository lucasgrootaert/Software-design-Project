package be.uantwerpen.sd.project.model.builder;

import be.uantwerpen.sd.project.model.Trip;

public class HolidayDirector {


    public Trip construct(TripBuilder builder) {
        builder.buildDestination();
        builder.buildAccommodation();
        builder.buildActivities();
        return builder.build();
    }
}