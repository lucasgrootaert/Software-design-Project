package be.uantwerpen.sd.project.model.itinerary;

public abstract class ExtraDecorator implements ItineraryItem {

    protected ItineraryItem item;

    public ExtraDecorator(ItineraryItem item) {
        this.item = item;
    }

    @Override
    public double getPrice() {
        return null;
    }

    @Override
    public String getDescription() {
        return null ;
    }

}
