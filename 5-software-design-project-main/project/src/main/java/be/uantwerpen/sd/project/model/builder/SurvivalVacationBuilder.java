package be.uantwerpen.sd.project.model.builder;

import be.uantwerpen.sd.project.model.Trip;

public class SurvivalVacationBuilder extends TripBuilder {

    @Override
    public void buildDestination() {
        // TODO

        System.out.println(" Destination vacation activities");
    }

    @Override
    public void buildAccommodation() {
        // TODO
        System.out.println(" Accommodation vacation activities");
    }

    @Override
    public void buildActivities() {
        // TODO
        System.out.println(" Survival vacation activities");

    }

    @Override
    Trip build() {
        return null;
    }
}
