package be.uantwerpen.sd.project.model.observer;

import be.uantwerpen.sd.project.model.Trip;
import be.uantwerpen.sd.project.model.pricing.PricingStrategy;

public class PriceCalculator implements TripObserver {

    private PricingStrategy strategy;

    public PriceCalculator(PricingStrategy strategy) {
        this.strategy = strategy;
    }

    @Override
    public void update(Trip trip) {
        double currentPrice = this.strategy.calculate(trip);
        trip.setTotalPrice(currentPrice);
    }
}
