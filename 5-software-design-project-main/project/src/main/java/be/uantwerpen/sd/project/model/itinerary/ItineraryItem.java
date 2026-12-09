package be.uantwerpen.sd.project.model.itinerary;

import java.time.LocalDateTime;

public interface ItineraryItem {

    double getPrice();

    String getDescription();

    LocalDateTime getDateTime();
}
