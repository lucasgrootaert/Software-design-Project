package be.uantwerpen.sd.project.model.pricing;

import be.uantwerpen.sd.project.model.Trip;
import be.uantwerpen.sd.project.model.itinerary.ItineraryItem;

public class SumStrategy implements PricingStrategy {

    @Override
    public double calculate(Trip trip) {
        double sum = 0;
        for(ItineraryItem item : trip.getItems()) {
            sum += item.getPrice();
        }
        return sum;
    }

    @Override
    public String getName(){
        return "Total";
    }


}
