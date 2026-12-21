package be.uantwerpen.sd.project.model.itinerary;

import be.uantwerpen.sd.project.model.ItemType;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public abstract class ExtraDecorator implements ItineraryItem {

    protected ItineraryItem item;
    private final double addPrice;
    private final String extraName;

    public ExtraDecorator(ItineraryItem item, double addPrice, String extraName) {
        this.item = item;
        this.addPrice = addPrice;
        this.extraName = extraName;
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

    @Override
    public String getTitle() {
        return item.getTitle();
    }

    @Override
    public String getLocation() {
        return item.getLocation();
    }

    @Override
    public ItemType getType() {
        return item.getType();
    }

    @Override
    public List<String> getExtras() {
        List<String> extras = new ArrayList<>(item.getExtras());
        extras.add(extraName);
        return extras;
    }

    @Override
    public ItineraryItem getBaseItem() {
        return item.getBaseItem();
    }



}
