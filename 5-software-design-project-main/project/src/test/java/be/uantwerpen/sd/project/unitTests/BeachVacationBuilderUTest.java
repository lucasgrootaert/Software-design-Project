package be.uantwerpen.sd.project.unitTests;

import be.uantwerpen.sd.project.model.ItemType;
import be.uantwerpen.sd.project.model.Trip;
import be.uantwerpen.sd.project.model.builder.BeachVacationBuilder;
import be.uantwerpen.sd.project.model.builder.HolidayDirector;
import be.uantwerpen.sd.project.model.itinerary.ItineraryItem;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

/*
 * Unit tests for BeachVacationBuilder (Builder pattern): the director uses it
 * to assemble a complete beach holiday.
 */
public class BeachVacationBuilderUTest {
    Trip trip; // the holiday built by the director

    @BeforeEach // runs again before every test
    public void setUp() {
        BeachVacationBuilder builder = new BeachVacationBuilder();
        HolidayDirector director = new HolidayDirector();
        trip = director.construct(builder);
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
