package be.uantwerpen.sd.project.model.builder;

import be.uantwerpen.sd.project.model.ItemType;
import be.uantwerpen.sd.project.model.itinerary.BasicItem;

import java.time.LocalDate;

// Concrete builder for the luxury holiday package.
public class LuxuryVacationBuilder extends TripBuilder {

    // Sets the title, destination, a 14-day period starting in 30 days and the description.
    @Override
    public void buildDestination() {
        LocalDate start = LocalDate.now().plusDays(30);
        trip.setTitle("Luxury vacation");
        trip.setDestination("Dubaï");
        trip.setStartDate(start);
        trip.setEndDate(start.plusDays(14));
        trip.setDescription("A luxury 2 week in Dubaï");
    }

    // Adds the accommodation item on the first day.
    @Override
    public void buildAccommodation() {
        trip.addItem(new BasicItem(
                "5 star hotel",
                trip.getStartDate().atTime(15, 0),
                ItemType.ACCOMMODATION,
                "Downtown Dubai",
                "14 nights in a hotel near the Burj Khalifa",
                9000.0));
    }

    // Adds the activity on the second day.
    @Override
    public void buildActivities() {
        trip.addItem(new BasicItem(
                "Camel trip",
                trip.getStartDate().plusDays(1).atTime(9, 0),
                ItemType.ACTIVITY,
                "Dubaï desert",
                "Luxury Trip to the Desert",
                150.0));
    }
}