package be.uantwerpen.sd.project.model.itinerary;

import be.uantwerpen.sd.project.model.ItemType;

import java.time.LocalDateTime;
import java.util.List;

// Concrete component: an itinerary item without extras.
public class BasicItem implements ItineraryItem {

    private String title;
    private LocalDateTime dateTime;
    private ItemType type;
    private String location;
    private String description;
    private double price;

    // Creates an item with all its details.
    public BasicItem(String title, LocalDateTime dateTime, ItemType type, String location, String description, double price){
        this.title = title;
        this.dateTime = dateTime;
        this.type = type;
        this.location = location;
        this.description = description;
        this.price = price;
    }

    // Returns the title.
    @Override
    public String getTitle() {
        return title;
    }

    // Returns the item type.
    @Override
    public ItemType getType() {
        return type;
    }

    // Returns the location.
    @Override
    public String getLocation() {
        return location;
    }

    // Returns the base price.
    @Override
    public double getPrice() {
        return price;
    }

    // Returns the description.
    @Override
    public String getDescription() {
        return description;
    }


    // Returns the date and time.
    @Override
    public LocalDateTime getDateTime() {
        return dateTime;
    }

    // A basic item has no extras.
    @Override
    public List<String> getExtras() {
        return List.of();
    }

    // A basic item is its own base item.
    @Override
    public ItineraryItem getBaseItem() {
        return this;
    }
}
