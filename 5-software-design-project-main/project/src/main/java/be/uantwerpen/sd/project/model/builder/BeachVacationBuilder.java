package be.uantwerpen.sd.project.model.builder;

import be.uantwerpen.sd.project.model.ItemType;
import be.uantwerpen.sd.project.model.itinerary.BasicItem;

import java.time.LocalDate;

public class BeachVacationBuilder extends TripBuilder {

    @Override
    public void buildDestination() {
        LocalDate start = LocalDate.now().plusDays(30);
        trip.setTitle("Beach vacation");
        trip.setDestination("Valencia");
        trip.setStartDate(start);
        trip.setEndDate(start.plusDays(7));
        trip.setDescription("A relaxing week at the beach");
    }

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