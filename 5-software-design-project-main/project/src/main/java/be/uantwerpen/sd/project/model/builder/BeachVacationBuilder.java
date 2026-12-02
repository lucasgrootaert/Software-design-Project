package be.uantwerpen.sd.project.model.builder;

import be.uantwerpen.sd.project.model.Trip;

public class BeachVacationBuilder extends TripBuilder {

    @Override
    public void buildDestination() {
        // TODO
        System.out.println(" beach vacation destination");
    }

    @Override
    public void buildAccommodation() {
        // TODO
        System.out.println(" beach vacation accommodation");
    }

    @Override
    public void buildActivities() {
        // TODO
        System.out.println(" beach vacation activities");
    }

    @Override
    public Trip build(){
        return new Trip();
    }
}