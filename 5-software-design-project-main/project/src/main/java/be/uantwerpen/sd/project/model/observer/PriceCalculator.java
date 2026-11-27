package be.uantwerpen.sd.project.model.observer;

import be.uantwerpen.sd.project.model.Trip;
import be.uantwerpen.sd.project.model.pricing.PricingStrategy;

public class PriceCalculator implements TripObserver {

    private PricingStrategy strategy;

    @Override
    public void update(Trip trip) {
        // TODO
    }
}
