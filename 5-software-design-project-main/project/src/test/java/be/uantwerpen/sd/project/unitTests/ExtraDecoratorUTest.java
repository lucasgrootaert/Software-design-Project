package be.uantwerpen.sd.project.unitTests;

import be.uantwerpen.sd.project.model.itinerary.BreakfastExtra;
import be.uantwerpen.sd.project.model.itinerary.InsuranceExtra;
import be.uantwerpen.sd.project.model.itinerary.ItineraryItem;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/*
 * Unit tests for the Decorator pattern: extras add to the price of an itinerary item.
 * The wrapped item is a Mockito mock: ExtraDecorator only depends on the ItineraryItem
 * interface (getPrice/getExtras/getBaseItem), so a real BasicItem is not needed here.
 */
public class ExtraDecoratorUTest {
    ItineraryItem item;

    @BeforeEach // runs again before every test
    public void setUp() {
        item = mock(ItineraryItem.class);
        when(item.getPrice()).thenReturn(100.00);
        when(item.getExtras()).thenReturn(List.of()); // no extras yet on the wrapped item
        when(item.getBaseItem()).thenReturn(item); // an undecorated item is its own base item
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
