package be.uantwerpen.sd.project.model.itinerary;

import java.time.LocalDateTime;

public abstract class ExtraDecorator implements ItineraryItem {

    protected ItineraryItem item;
    private final double addPrice;

    public ExtraDecorator(ItineraryItem item, double addPrice) {
        this.item = item;
        this.addPrice = addPrice;
    }

    @Override
    public double getPrice() {
        return item.getPrice() + addPrice;
    }

    @Override
    public String getDescription() {
        return item.getDescription() ;
    }

    @Override
    public LocalDateTime getDateTime() {
        return item.getDateTime();
    }
}
