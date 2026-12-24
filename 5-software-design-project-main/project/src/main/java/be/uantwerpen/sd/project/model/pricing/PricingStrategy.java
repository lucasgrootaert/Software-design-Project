package be.uantwerpen.sd.project.model.pricing;

import be.uantwerpen.sd.project.model.Trip;

// Strategy interface (Strategy pattern) for calculating the price of a trip.
public interface PricingStrategy {

    // Calculates the price of the given trip.
    double calculate(Trip trip);

    // Returns the name shown in the user interface.
    String getName();

}
