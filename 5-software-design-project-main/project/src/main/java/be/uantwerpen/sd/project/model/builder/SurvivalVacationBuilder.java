package be.uantwerpen.sd.project.model.builder;

import be.uantwerpen.sd.project.model.ItemType;
import be.uantwerpen.sd.project.model.itinerary.BasicItem;

import java.time.LocalDate;

// Concrete builder for the survival holiday package.
public class SurvivalVacationBuilder extends TripBuilder {

    // Sets the title, destination, a 30-day period starting in 30 days and the description.
    @Override
    public void buildDestination() {
        LocalDate start = LocalDate.now().plusDays(30);
        trip.setTitle("Survival vacation");
        trip.setDestination("Patagonia");
        trip.setStartDate(start);
        trip.setEndDate(start.plusDays(30));
        trip.setDescription("A survival month in Patagonia");
    }

    // Adds the accommodation item on the first day.
    @Override
    public void buildAccommodation() {
        trip.addItem(new BasicItem(
                "survival camp",
                trip.getStartDate().atTime(10, 0),
                ItemType.ACCOMMODATION,
                "Patagonia desert",
                "30 nights of surviving in the woods and desert",
                5000.0));
    }

    // Adds the activity on the second day.
    @Override
    public void buildActivities() {
        trip.addItem(new BasicItem(
                "Hike trip",
                trip.getStartDate().plusDays(1).atTime(9, 0),
                ItemType.ACTIVITY,
                "Patagonia desert",
                "A wild survival hike trip",
                150.0));
    }
}