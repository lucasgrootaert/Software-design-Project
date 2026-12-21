package be.uantwerpen.sd.project.model.itinerary;

import be.uantwerpen.sd.project.model.ItemType;

import java.time.LocalDateTime;
import java.util.List;

public interface ItineraryItem {

    double getPrice();

    String getDescription();

    LocalDateTime getDateTime();

    String getTitle();

    String getLocation();

    ItemType getType();

    List<String> getExtras();

    ItineraryItem getBaseItem();

}
