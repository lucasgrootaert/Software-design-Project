package be.uantwerpen.sd.project.model.builder;

import be.uantwerpen.sd.project.model.ItemType;
import be.uantwerpen.sd.project.model.itinerary.BasicItem;

import java.time.LocalDate;

// Concrete builder for the beach holiday package.
public class BeachVacationBuilder extends TripBuilder {

    // Sets the title, destination, a 7-day period starting in 30 days and the description.
    @Override
    public void buildDestination() {
        LocalDate start = LocalDate.now().plusDays(30);
        trip.setTitle("Beach vacation");
        trip.setDestination("Valencia");
        trip.setStartDate(start);
        trip.setEndDate(start.plusDays(7));
        trip.setDescription("A relaxing week at the beach");
    }

    // Adds the accommodation item on the first day.
    @Override
    public void buildAccommodation() {
        trip.addItem(new BasicItem(
                "Beach hotel",
                trip.getStartDate().atTime(15, 0),
                ItemType.ACCOMMODATION,
                "Malvarrosa Beach",
                "7 nights in a hotel near the beach",
                700.0));
    }

    // Adds the activity on the second day.
    @Override
    public void buildActivities() {
        trip.addItem(new BasicItem(
                "Surf lesson",
                trip.getStartDate().plusDays(1).atTime(10, 0),
                ItemType.ACTIVITY,
                "Malvarrosa Beach",
                "Beginner surf lesson",
                60.0));
    }
}