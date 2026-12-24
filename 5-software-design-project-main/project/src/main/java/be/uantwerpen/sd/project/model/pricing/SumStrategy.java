package be.uantwerpen.sd.project.model.pricing;

import be.uantwerpen.sd.project.model.Trip;
import be.uantwerpen.sd.project.model.itinerary.ItineraryItem;

// Concrete strategy: the price is the total of all itinerary items.
public class SumStrategy implements PricingStrategy {

    // Adds up the prices of all items, including their extras.
    @Override
    public double calculate(Trip trip) {
        double sum = 0;
        for(ItineraryItem item : trip.getItems()) {
            sum += item.getPrice();
        }
        return sum;
    }

    // Returns "Total".
    @Override
    public String getName(){
        return "Total";
    }


}
