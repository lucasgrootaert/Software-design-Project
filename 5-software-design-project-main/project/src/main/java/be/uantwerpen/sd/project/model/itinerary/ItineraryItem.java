package be.uantwerpen.sd.project.model.itinerary;

import java.time.OffsetDateTime;

public interface ItineraryItem {

    double getPrice();

    String getDescription();

    OffsetDateTime getDateTime();
}
