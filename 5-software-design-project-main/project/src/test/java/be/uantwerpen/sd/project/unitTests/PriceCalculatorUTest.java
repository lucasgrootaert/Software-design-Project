package be.uantwerpen.sd.project.unitTests;

import be.uantwerpen.sd.project.model.Trip;
import be.uantwerpen.sd.project.model.observer.PriceCalculator;
import be.uantwerpen.sd.project.model.pricing.PricingStrategy;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

/*
 * Unit tests for PriceCalculator (Observer pattern): it lets the pricing strategy
 * calculate the price and stores the result in the trip.
 */
public class PriceCalculatorUTest {
    PricingStrategy strategy;
    Trip trip;
    PriceCalculator calculator;

    @BeforeEach // runs again before every test
    public void setUp() {
        strategy = mock(PricingStrategy.class);
        trip = new Trip();
        calculator = new PriceCalculator(strategy);
    }

    // An update stores the price calculated by the strategy in the trip.
    @Test
    public void update_StoresCalculatedPrice_Test() {
        when(strategy.calculate(trip)).thenReturn(250.00);

        calculator.update(trip);

        assertEquals(250.00, trip.getTotalPrice(), 0.001);
    }

    // After switching, only the new strategy is used.
    @Test
    public void setStrategy_UsesNewStrategy_Test() {
        PricingStrategy newStrategy = mock(PricingStrategy.class);
        when(newStrategy.calculate(trip)).thenReturn(75.00);

        calculator.setStrategy(newStrategy);
        calculator.update(trip);

        assertEquals(75.00, trip.getTotalPrice(), 0.001);
        verify(strategy, never()).calculate(trip);
    }

}
