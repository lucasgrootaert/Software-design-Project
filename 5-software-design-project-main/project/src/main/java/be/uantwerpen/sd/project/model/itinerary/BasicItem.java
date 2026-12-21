package be.uantwerpen.sd.project.model.itinerary;

import be.uantwerpen.sd.project.model.ItemType;

import java.time.LocalDateTime;
import java.util.List;

public class BasicItem implements ItineraryItem {

    private String title;
    private LocalDateTime dateTime;
    private ItemType type;
    private String location;
    private String description;
    private double price;

    public BasicItem(String title, LocalDateTime dateTime, ItemType type, String location, String description, double price){
        this.title = title;
        this.dateTime = dateTime;
        this.type = type;
        this.location = location;
        this.description = description;
        this.price = price;
    }

    @Override
    public String getTitle() {
        return title;
    }
    @Override
    public ItemType getType() {
        return type;
    }
    @Override
    public String getLocation() {
        return location;
    }
    @Override
    public double getPrice() {
        return price;
    }

    @Override
    public String getDescription() {
        return description;
    }


    @Override
    public LocalDateTime getDateTime() {
        return dateTime;
    }

    @Override
    public List<String> getExtras() {
        return List.of();
    }

    @Override
    public ItineraryItem getBaseItem() {
        return this;
    }
}
