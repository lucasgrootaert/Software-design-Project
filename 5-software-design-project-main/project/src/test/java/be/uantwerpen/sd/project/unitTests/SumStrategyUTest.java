package be.uantwerpen.sd.project.unitTests;

import be.uantwerpen.sd.project.model.Traveller;
import be.uantwerpen.sd.project.model.Trip;
import be.uantwerpen.sd.project.model.itinerary.ItineraryItem;
import be.uantwerpen.sd.project.model.pricing.SumStrategy;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/*
 * Unit tests for SumStrategy: the total price is the sum of all item prices,
 * independent of the number of travellers. Items and travellers are Mockito mocks.
 */
public class SumStrategyUTest {
    private SumStrategy strategy;
    private Trip trip;

    @BeforeEach // runs again before every test
    public void setUp() {
        strategy = new SumStrategy();
        trip = new Trip();
    }

    // The prices of all items in the trip are added up.
    @Test
    public void calculate_MultipleItems_ReturnSum(){
        ItineraryItem item1 = mock(ItineraryItem.class);
        ItineraryItem item2 = mock(ItineraryItem.class);
        when(item1.getPrice()).thenReturn(100.0);
        when(item2.getPrice()).thenReturn(50.0);

        trip.addItem(item1);
        trip.addItem(item2);

        double result = strategy.calculate(trip);
        assertEquals(150.00, result, 0.001);
    }

    // A trip without items costs nothing.
    @Test
    public void calculate_NoItems_ReturnsZero(){
        double result = strategy.calculate(trip);
        assertEquals(0, result, 0.001);
    }

    // Unlike PerPersonStrategy, travellers do not change the total.
    @Test
    public void calculate_WithTravellers_DoesNotDivide(){
        ItineraryItem item1 = mock(ItineraryItem.class);
        when (item1.getPrice()).thenReturn(100.0);
        trip.addItem(item1);

        Traveller traveller1 = mock(Traveller.class);
        Traveller traveller2 = mock(Traveller.class);
        trip.addTraveller(traveller1);
        trip.addTraveller(traveller2);

        double result = strategy.calculate(trip);
        assertEquals(100.00, result, 0.001);
    }
}
