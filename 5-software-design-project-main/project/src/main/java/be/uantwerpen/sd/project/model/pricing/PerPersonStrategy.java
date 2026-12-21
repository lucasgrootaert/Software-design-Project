package be.uantwerpen.sd.project.model.pricing;

import be.uantwerpen.sd.project.model.Trip;

public class PerPersonStrategy implements PricingStrategy {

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

    @Override
    public String getName(){
        return "Per person";
    }
}
