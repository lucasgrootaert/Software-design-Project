package be.uantwerpen.sd.project.model.pricing;

import be.uantwerpen.sd.project.model.Trip;

// Concrete strategy: the total price is divided over the travellers.
public class PerPersonStrategy implements PricingStrategy {

    // Returns the price per traveller, or the full total if there are no travellers.
    @Override
    public double calculate(Trip trip) {
        SumStrategy sumStrategy = new SumStrategy();
        double totalprice = sumStrategy.calculate(trip);
        int numberOfTravellers = trip.getTravellers().size();
        if (numberOfTravellers == 0) {
            return totalprice;
        }
        return totalprice / numberOfTravellers;
    }

    // Returns "Per person".
    @Override
    public String getName(){
        return "Per person";
    }
}
