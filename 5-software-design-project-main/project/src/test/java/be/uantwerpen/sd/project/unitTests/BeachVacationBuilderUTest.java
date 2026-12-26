package be.uantwerpen.sd.project.unitTests;

import be.uantwerpen.sd.project.model.ItemType;
import be.uantwerpen.sd.project.model.Trip;
import be.uantwerpen.sd.project.model.builder.BeachVacationBuilder;
import be.uantwerpen.sd.project.model.itinerary.ItineraryItem;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

/*
 * Unit tests for BeachVacationBuilder (Builder pattern) in isolation: we call its
 * three build steps directly instead of going through HolidayDirector, so this test
 * does not depend on the director also behaving correctly.
 */
public class BeachVacationBuilderUTest {
    Trip trip; // the holiday built by the builder

    @BeforeEach // runs again before every test
    public void setUp() {
        BeachVacationBuilder builder = new BeachVacationBuilder();
        // buildDestination() must run first: it sets the trip's start date, which
        // buildAccommodation()/buildActivities() rely on to place their items.
        builder.buildDestination();
        builder.buildAccommodation();
        builder.buildActivities();
        trip = builder.build();
    }

    // The trip gets the right title and destination and ends 7 days after it starts.
    @Test
    public void construct_SetsTripDetails() {
        assertEquals("Beach vacation", trip.getTitle());
        assertEquals("Valencia", trip.getDestination());
        assertEquals(trip.getStartDate().plusDays(7),trip.getEndDate());
    }

    // Day 1 has the accommodation (700), day 2 has the activity (60).
    @Test
    public void construct_AddsTwoItems(){
        List<ItineraryItem> firstDay = trip.getItemsForDay(trip.getStartDate());
        List<ItineraryItem> secondDay = trip.getItemsForDay(trip.getStartDate().plusDays(1));
        assertEquals(1, firstDay.size());
        assertEquals(700,firstDay.get(0).getPrice());
        assertEquals(ItemType.ACCOMMODATION, firstDay.get(0).getType());
        assertEquals(1, secondDay.size());
        assertEquals(60,secondDay.get(0).getPrice());
        assertEquals(ItemType.ACTIVITY, secondDay.get(0).getType());
    }

}
