package be.uantwerpen.sd.project.model.builder;

import be.uantwerpen.sd.project.model.ItemType;
import be.uantwerpen.sd.project.model.itinerary.BasicItem;

import java.time.LocalDate;

public class SurvivalVacationBuilder extends TripBuilder {

    @Override
    public void buildDestination() {
        LocalDate start = LocalDate.now().plusDays(30);
        trip.setTitle("Survival vacation");
        trip.setDestination("Patagonia");
        trip.setStartDate(start);
        trip.setEndDate(start.plusDays(30));
        trip.setDescription("A survival month in Patagonia");
    }

    @Override
    public void buildAccommodation() {
        trip.addItem(new BasicItem(
                "survival camp",
                trip.getStartDate().atTime(1, 0),
                ItemType.ACCOMMODATION,
                "Patagonia dessert",
                "30 nights of surviving in the woods and dessert",
                5000.0));
    }

    @Override
    public void buildActivities() {
        trip.addItem(new BasicItem(
                "Cammel trip",
                trip.getStartDate().plusDays(1).atTime(9, 0),
                ItemType.ACTIVITY,
                "Dubaï desert",
                "Luxury Trip to the Dessert",
                150.0));
    }
}