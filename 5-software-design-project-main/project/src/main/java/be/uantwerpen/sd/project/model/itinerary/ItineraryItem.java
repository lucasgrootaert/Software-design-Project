package be.uantwerpen.sd.project.model.itinerary;

import be.uantwerpen.sd.project.model.ItemType;

import java.time.LocalDateTime;
import java.util.List;

// Common interface of basic items and decorators (Decorator pattern).
public interface ItineraryItem {

    // Returns the price, including any extras.
    double getPrice();

    // Returns the description.
    String getDescription();

    // Returns the date and time.
    LocalDateTime getDateTime();

    // Returns the title.
    String getTitle();

    // Returns the location.
    String getLocation();

    // Returns the item type.
    ItemType getType();

    // Returns the names of the added extras.
    List<String> getExtras();

    // Returns the item without any extras.
    ItineraryItem getBaseItem();

}
