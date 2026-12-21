package be.uantwerpen.sd.project.model.pricing;

import be.uantwerpen.sd.project.model.Trip;

public interface PricingStrategy {

    double calculate(Trip trip);

    String getName();

}
