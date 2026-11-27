package be.uantwerpen.sd.project.model.itinerary;

public abstract class ExtraDecorator implements ItineraryItem {

    protected ItineraryItem item;

    public ExtraDecorator(ItineraryItem item) {
        this.item = item;
    }

    @Override
    public double getPrice() {
        // TODO
        return 0;
    }

    @Override
    public String getDescription() {
        // TODO
        return null;
    }
}
