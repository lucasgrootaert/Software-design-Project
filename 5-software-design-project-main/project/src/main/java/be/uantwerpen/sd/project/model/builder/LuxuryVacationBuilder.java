package be.uantwerpen.sd.project.model.builder;

import be.uantwerpen.sd.project.model.ItemType;
import be.uantwerpen.sd.project.model.itinerary.BasicItem;

import java.time.LocalDate;

public class LuxuryVacationBuilder extends TripBuilder {

    @Override
    public void buildDestination() {
        LocalDate start = LocalDate.now().plusDays(30);
        trip.setTitle("Luxury vacation");
        trip.setDestination("Dubaï");
        trip.setStartDate(start);
        trip.setEndDate(start.plusDays(14));
        trip.setDescription("A luxury week in Dubaï");
    }

    @Override
    public void buildAccommodation() {
        trip.addItem(new BasicItem(
                "5 star hotel",
                trip.getStartDate().atTime(15, 0),
                ItemType.ACCOMMODATION,
                "Malvarrosa Beach",
                "14 nights in a hotel near the Burj Khalifa ",
                9000.0));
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