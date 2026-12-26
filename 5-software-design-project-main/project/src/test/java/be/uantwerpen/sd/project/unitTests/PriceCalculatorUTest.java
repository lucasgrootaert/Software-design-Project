package be.uantwerpen.sd.project.unitTests;

import be.uantwerpen.sd.project.model.Trip;
import be.uantwerpen.sd.project.model.observer.PriceCalculator;
import be.uantwerpen.sd.project.model.pricing.PricingStrategy;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.mockito.Mockito.*;

/*
 * Unit tests for PriceCalculator (Observer pattern): it lets the pricing strategy
 * calculate the price and stores the result in the trip.
 * Trip is a mock: a mock does not keep real field state, so instead of reading
 * trip.getTotalPrice() back we verify that calculator.update() called
 * trip.setTotalPrice(...) with the price the strategy returned.
 */
public class PriceCalculatorUTest {
    PricingStrategy strategy;
    Trip trip;
    PriceCalculator calculator;

    @BeforeEach // runs again before every test
    public void setUp() {
        strategy = mock(PricingStrategy.class);
        trip = mock(Trip.class);
        calculator = new PriceCalculator(strategy);
    }

    // An update passes the price calculated by the strategy on to the trip.
    @Test
    public void update_StoresCalculatedPrice_Test() {
        when(strategy.calculate(trip)).thenReturn(250.00);

        calculator.update(trip);

        verify(trip).setTotalPrice(250.00);
    }

    // After switching, only the new strategy is used.
    @Test
    public void setStrategy_UsesNewStrategy_Test() {
        PricingStrategy newStrategy = mock(PricingStrategy.class);
        when(newStrategy.calculate(trip)).thenReturn(75.00);

        calculator.setStrategy(newStrategy);
        calculator.update(trip);

        verify(trip).setTotalPrice(75.00);
        verify(strategy, never()).calculate(trip);
    }

}
