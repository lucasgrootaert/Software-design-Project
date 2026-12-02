package be.uantwerpen.sd.project.model.itinerary;

import be.uantwerpen.sd.project.model.ItemType;

import java.time.LocalDateTime;

public class BasicItem implements ItineraryItem {

    private String title;
    private LocalDateTime dateTime;
    private ItemType type;
    private String location;
    private String description;
    private double price;

    @Override
    public double getPrice() {
        return price;
    }

    @Override
    public String getDescription() {
        return description;
    }
}
