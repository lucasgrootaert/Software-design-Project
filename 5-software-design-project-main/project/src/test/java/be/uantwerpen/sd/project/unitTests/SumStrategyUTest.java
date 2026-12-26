package be.uantwerpen.sd.project.unitTests;

import be.uantwerpen.sd.project.model.Trip;
import be.uantwerpen.sd.project.model.itinerary.ItineraryItem;
import be.uantwerpen.sd.project.model.pricing.SumStrategy;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

/*
 * Unit tests for SumStrategy: the total price is the sum of all item prices,
 * independent of the number of travellers. Trip and the items are Mockito mocks:
 * SumStrategy only calls trip.getItems(), so we stub that directly instead of
 * building a real Trip with real items.
 */
public class SumStrategyUTest {
    private SumStrategy strategy;
    private Trip trip;

    @BeforeEach // runs again before every test
    public void setUp() {
        strategy = new SumStrategy();
        trip = mock(Trip.class);
    }

    // The prices of all items in the trip are added up.
    @Test
    public void calculate_MultipleItems_ReturnSum(){
        ItineraryItem item1 = mock(ItineraryItem.class);
        ItineraryItem item2 = mock(ItineraryItem.class);
        when(item1.getPrice()).thenReturn(100.0);
        when(item2.getPrice()).thenReturn(50.0);
        when(trip.getItems()).thenReturn(List.of(item1, item2));

        double result = strategy.calculate(trip);
        assertEquals(150.00, result, 0.001);
    }

    // A trip without items costs nothing.
    @Test
    public void calculate_NoItems_ReturnsZero(){
        when(trip.getItems()).thenReturn(List.of());

        double result = strategy.calculate(trip);
        assertEquals(0, result, 0.001);
    }

    // Unlike PerPersonStrategy, travellers do not change the total: SumStrategy must
    // not even need to look at trip.getTravellers().
    @Test
    public void calculate_WithTravellers_DoesNotDivide(){
        ItineraryItem item1 = mock(ItineraryItem.class);
        when(item1.getPrice()).thenReturn(100.0);
        when(trip.getItems()).thenReturn(List.of(item1));

        double result = strategy.calculate(trip);

        assertEquals(100.00, result, 0.001);
        verify(trip, never()).getTravellers();
    }
}
