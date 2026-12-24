package be.uantwerpen.sd.project.model.itinerary;

// Concrete decorator that adds breakfast.
public class BreakfastExtra extends ExtraDecorator {

    // Adds breakfast to the item for 5 euro.
    public BreakfastExtra(ItineraryItem item) {
        super(item,5, "breakfast");
    }

}
