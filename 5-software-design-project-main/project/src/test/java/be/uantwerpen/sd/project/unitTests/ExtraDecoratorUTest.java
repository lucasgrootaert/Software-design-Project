package be.uantwerpen.sd.project.unitTests;

import be.uantwerpen.sd.project.model.ItemType;
import be.uantwerpen.sd.project.model.itinerary.BasicItem;
import be.uantwerpen.sd.project.model.itinerary.BreakfastExtra;
import be.uantwerpen.sd.project.model.itinerary.InsuranceExtra;
import be.uantwerpen.sd.project.model.itinerary.ItineraryItem;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

/*
 * Unit tests for the Decorator pattern: extras add to the price of an itinerary item.
 */
public class ExtraDecoratorUTest {
    ItineraryItem item;

    @BeforeEach // runs again before every test
    public void setUp() {
        item = new BasicItem("Hotel", LocalDateTime.of(2027, 5, 1, 15, 0),ItemType.ACCOMMODATION,"Valencia", "1 night in hotel", 100.00);
    }

    // Breakfast raises the price by 5 and leaves the wrapped item unchanged.
    @Test
    public void breakfast_AddsPriceAndName_Test() {
        ItineraryItem decorated = new BreakfastExtra(item);

        assertEquals(105.00, decorated.getPrice(), 0.001);
        assertTrue(decorated.getExtras().contains("breakfast"));
        assertEquals(100.00, item.getPrice(), 0.001);
    }

    // Stacked extras add up, and the original item can still be retrieved.
    @Test
    public void twoExtras_AreStacked_Test() {
        ItineraryItem decorated = new InsuranceExtra(new BreakfastExtra(item));

        assertEquals(120.00, decorated.getPrice(), 0.001);
        assertTrue(decorated.getExtras().contains("breakfast"));
        assertTrue(decorated.getExtras().contains("insurance"));
        assertSame(item, decorated.getBaseItem());
    }

}
