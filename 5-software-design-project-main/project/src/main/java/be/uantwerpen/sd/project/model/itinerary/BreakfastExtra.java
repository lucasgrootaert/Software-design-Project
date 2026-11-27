package be.uantwerpen.sd.project.model.itinerary;

public class BreakfastExtra extends ExtraDecorator {

    public BreakfastExtra(ItineraryItem item) {
        super(item);
    }

    @Override
    public double getPrice() {
        // TODO
        return 0;
    }
}
