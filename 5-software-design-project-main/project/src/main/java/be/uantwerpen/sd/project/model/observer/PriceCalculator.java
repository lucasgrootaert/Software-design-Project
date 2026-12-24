package be.uantwerpen.sd.project.model.observer;

import be.uantwerpen.sd.project.model.Trip;
import be.uantwerpen.sd.project.model.pricing.PricingStrategy;

// Observer that recalculates the price of a trip with the current pricing strategy.
public class PriceCalculator implements TripObserver {

    private PricingStrategy strategy;

    // Creates a calculator that uses the given strategy.
    public PriceCalculator(PricingStrategy strategy) {
        this.strategy = strategy;
    }

    // Switches to another pricing strategy.
    public void setStrategy(PricingStrategy strategy) {
        this.strategy = strategy;
    }

    // Returns the current strategy.
    public PricingStrategy getStrategy() {
        return strategy;
    }

    // Calculates the price and stores it in the trip.
    @Override
    public void update(Trip trip) {
        double currentPrice = this.strategy.calculate(trip);
        trip.setTotalPrice(currentPrice);
    }
}
