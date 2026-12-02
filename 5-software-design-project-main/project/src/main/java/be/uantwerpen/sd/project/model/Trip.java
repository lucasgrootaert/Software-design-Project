package be.uantwerpen.sd.project.model;

import be.uantwerpen.sd.project.model.itinerary.ItineraryItem;
import be.uantwerpen.sd.project.model.observer.TripObserver;

import java.time.LocalDate;
import java.util.List;

public class Trip {

    private String title;
    private String destination;
    private LocalDate startDate;
    private LocalDate endDate;
    private String description;
    private List<Traveller> travellers;
    private List<ItineraryItem> items;
    private List<TripObserver> observers;
    private double totalPrice;

    public void addItem(ItineraryItem item) {
        // TODO
        items.add(item);
    }

    public void removeItem(ItineraryItem item) {
        // TODO
        items.remove(item);
    }

    public List<ItineraryItem> getItemsForDay(LocalDate date) {
        // TODO
        if (startDate.isBefore(date)) {
            return null;
        } else {
            return items;
        }
    }

    public void addObserver(TripObserver o) {
        // TODO
        observers.add(o);
    }

    private void notifyObservers() {
        // TODO
        observers.forEach(o -> o.update(this));
    }
}
