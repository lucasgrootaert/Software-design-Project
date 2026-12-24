package be.uantwerpen.sd.project.model;

import be.uantwerpen.sd.project.model.itinerary.ItineraryItem;
import be.uantwerpen.sd.project.model.observer.TripObserver;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

// Model class of a trip. It holds the trip details, travellers and itinerary items
// and notifies its observers (Observer pattern), e.g. to recalculate the price.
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

    // CONSTRUCTOR (empty values)
    // Creates an empty trip with default values.
    public Trip() {
        this.travellers = new ArrayList<Traveller>();
        this.observers = new ArrayList<>();
        this.title = "";
        this.destination = "";
        this.startDate = LocalDate.now();
        this.endDate = LocalDate.now();
        this.description = "";
        this.items = new ArrayList<>();
        this.totalPrice = 0.0;
    }

    // GETTERS
    // Returns the title.
    public String getTitle() {
        return title;
    }

    // Returns the destination.
    public String getDestination() {
        return destination;
    }

    // Returns the first day of the trip.
    public LocalDate getStartDate() {
        return startDate;
    }

    // Returns the last day of the trip.
    public LocalDate getEndDate() {
        return endDate;
    }

    // Returns the description.
    public String getDescription() {
        return description;
    }

    // Returns an unmodifiable copy of the travellers.
    public List<Traveller> getTravellers() {
        return List.copyOf(this.travellers);
    }

    // Returns an unmodifiable copy of the itinerary items.
    public List<ItineraryItem> getItems() {
        return List.copyOf(items);
    }

    // Returns an unmodifiable copy of the observers.
    public List<TripObserver> getObservers() {
        return List.copyOf(observers);
    }

    // Returns the last calculated price.
    public double getTotalPrice() {
        return totalPrice;
    }

    //SETTERS
    // Sets the title.
    public void setTitle(String title) {
        this.title = title;
    }

    // Sets the destination.
    public void setDestination(String destination) {
        this.destination = destination;
    }

    // Sets the first day of the trip.
    public void setStartDate(LocalDate startDate) {
        this.startDate = startDate;
    }

    // Sets the last day of the trip.
    public void setEndDate(LocalDate endDate) {
        this.endDate = endDate;
    }

    // Sets the description.
    public void setDescription(String description) {
        this.description = description;
    }

    // Replaces the travellers with a copy of the list and notifies the observers.
    public void setTravellers(List<Traveller> travellers) {
        this.travellers = new ArrayList<>(travellers);
        this.notifyObservers();
    }

    // Replaces the items with a copy of the list and notifies the observers.
    public void setItems(List<ItineraryItem> items) {
        this.items = new ArrayList<>(items);
        this.notifyObservers();
    }

    // Replaces the observers with a copy of the list and notifies them.
    public void setObservers(List<TripObserver> observers) {
        this.observers = new ArrayList<>(observers);
        this.notifyObservers();
    }

    // Stores the price; does not notify, so an observer can call it safely.
    public void setTotalPrice(double totalPrice) {
        this.totalPrice = totalPrice;
    }


    // ITEMS
    // Adds an item and notifies the observers.
    public void addItem(ItineraryItem item) {
        items.add(item);
        this.notifyObservers();
    }

    // Removes an item and notifies the observers.
    public void removeItem(ItineraryItem item) {
        items.remove(item);
        this.notifyObservers();
    }

    // Replaces an item at the same position; throws if the old item is not in the trip.
    public void replaceItem(ItineraryItem oldItem, ItineraryItem newItem) {
        int index = items.indexOf(oldItem);
        if (index < 0) {
            throw new IllegalArgumentException("Item not found in trip");
        }
        items.set(index, newItem);
        this.notifyObservers();
    }

    // Returns the items of one day in chronological order; empty outside the trip period.
    public List<ItineraryItem> getItemsForDay(LocalDate date) {
        if (date.isBefore(startDate) || date.isAfter(endDate)) {
            return new ArrayList<>();
        }
        return items.stream().filter(i -> i.getDateTime().toLocalDate().equals(date)).sorted(Comparator.comparing(ItineraryItem::getDateTime)).toList();
    }


    // TRAVELLERS
    // Adds a traveller and notifies the observers.
    public void addTraveller(Traveller traveller) {
        travellers.add(traveller);
        this.notifyObservers();
    }

    // Removes a traveller and notifies the observers.
    public void removeTraveller(Traveller traveller) {
        travellers.remove(traveller);
        this.notifyObservers();
    }

    // Registers an observer and updates it immediately.
    public void addObserver(TripObserver o) {
        observers.add(o);
        o.update(this);
    }

    // Calls update() on every observer.
    private void notifyObservers() {
        observers.forEach(o -> o.update(this));
    }
}

