package be.uantwerpen.sd.project.unitTests;

import be.uantwerpen.sd.project.model.Traveller;
import be.uantwerpen.sd.project.model.Trip;
import be.uantwerpen.sd.project.model.itinerary.ItineraryItem;
import be.uantwerpen.sd.project.model.pricing.PerPersonStrategy;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/*
 * Unit tests for PerPersonStrategy: the total item price is divided by the
 * number of travellers. Trip, the items and the travellers are Mockito mocks:
 * PerPersonStrategy only calls trip.getItems() and trip.getTravellers(), so we
 * stub those two directly instead of building a real Trip.
 */
public class PerPersonStrategyUTest {
    private PerPersonStrategy strategy;
    private Trip trip;

    @BeforeEach // runs again before every test
    public void setUp() {
        strategy = new PerPersonStrategy();
        trip = mock(Trip.class);
    }

    // The total is split over both travellers.
    @Test
    public void calculate_TwoTravellers_DevidesTotal(){
        ItineraryItem item = mock(ItineraryItem.class);
        when(item.getPrice()).thenReturn(100.00);
        when(trip.getItems()).thenReturn(List.of(item));

        Traveller traveller1 = mock(Traveller.class);
        Traveller traveller2 = mock(Traveller.class);
        when(trip.getTravellers()).thenReturn(List.of(traveller1, traveller2));

        double result = strategy.calculate(trip);

        assertEquals(50.00, result, 0.001);
    }

    // Without travellers the full total is returned (no division by zero).
    @Test
    public void calculate_NoTravellers_ReturnsTotal(){
        ItineraryItem item = mock(ItineraryItem.class);
        when(item.getPrice()).thenReturn(100.00);
        when(trip.getItems()).thenReturn(List.of(item));
        when(trip.getTravellers()).thenReturn(List.of());

        double result = strategy.calculate(trip);
        assertEquals(100.00, result, 0.001);
    }

    // A trip without items costs nothing, even with a traveller.
    @Test
    public void calculate_NoItems_ReturnsZero(){
        when(trip.getItems()).thenReturn(List.of());
        when(trip.getTravellers()).thenReturn(List.of(mock(Traveller.class)));

        double result = strategy.calculate(trip);
        assertEquals(0, result, 0.001);
    }
}
