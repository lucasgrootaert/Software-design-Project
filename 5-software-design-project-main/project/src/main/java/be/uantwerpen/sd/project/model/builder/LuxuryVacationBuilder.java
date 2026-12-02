package be.uantwerpen.sd.project.model.builder;

import be.uantwerpen.sd.project.model.Trip;

public class LuxuryVacationBuilder extends TripBuilder {

    @Override
    public void buildDestination() {
        // TODO
        System.out.println(" Luxury vacation destination");

    }

    @Override
    public void buildAccommodation() {
        // TODO
        System.out.println(" Luxury vacation accommodation");

    }

    @Override
    public void buildActivities() {
        // TODO
        System.out.println(" Activities vacation activities");

    }

    @Override
    public Trip build(){
        return new Trip();
    }
}