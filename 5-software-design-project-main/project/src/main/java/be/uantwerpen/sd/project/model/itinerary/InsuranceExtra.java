package be.uantwerpen.sd.project.model.itinerary;

// Concrete decorator that adds insurance.
public class InsuranceExtra extends ExtraDecorator {

    // Adds insurance to the item for 15 euro.
    public InsuranceExtra(ItineraryItem item) {
        super(item,15, "insurance");
    }
}
