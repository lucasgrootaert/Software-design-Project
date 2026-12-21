package be.uantwerpen.sd.project.model.itinerary;

public class InsuranceExtra extends ExtraDecorator {

    public InsuranceExtra(ItineraryItem item) {
        super(item,15, "insurance");
    }
}
