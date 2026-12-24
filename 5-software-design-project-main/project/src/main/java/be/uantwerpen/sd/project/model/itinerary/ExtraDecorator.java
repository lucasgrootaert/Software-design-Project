package be.uantwerpen.sd.project.model.itinerary;

import be.uantwerpen.sd.project.model.ItemType;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

// Abstract decorator: wraps an item and adds an extra with its own price,
// without changing the wrapped item.
public abstract class ExtraDecorator implements ItineraryItem {

    protected ItineraryItem item;
    private final double addPrice;
    private final String extraName;

    // Wraps the item with the price and name of the extra.
    public ExtraDecorator(ItineraryItem item, double addPrice, String extraName) {
        this.item = item;
        this.addPrice = addPrice;
        this.extraName = extraName;
    }

    // Adds the price of this extra to that of the wrapped item.
    @Override
    public double getPrice() {
        return item.getPrice() + addPrice;
    }

    // Delegates to the wrapped item.
    @Override
    public String getDescription() {
        return item.getDescription() ;
    }

    // Delegates to the wrapped item.
    @Override
    public LocalDateTime getDateTime() {
        return item.getDateTime();
    }

    // Delegates to the wrapped item.
    @Override
    public String getTitle() {
        return item.getTitle();
    }

    // Delegates to the wrapped item.
    @Override
    public String getLocation() {
        return item.getLocation();
    }

    // Delegates to the wrapped item.
    @Override
    public ItemType getType() {
        return item.getType();
    }

    // Returns the extras of the wrapped item plus this one.
    @Override
    public List<String> getExtras() {
        List<String> extras = new ArrayList<>(item.getExtras());
        extras.add(extraName);
        return extras;
    }

    // Unwraps all decorators down to the basic item.
    @Override
    public ItineraryItem getBaseItem() {
        return item.getBaseItem();
    }



}
