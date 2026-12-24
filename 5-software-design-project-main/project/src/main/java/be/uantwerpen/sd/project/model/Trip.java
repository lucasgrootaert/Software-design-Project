package be.uantwerpen.sd.project.model;

import be.uantwerpen.sd.project.model.itinerary.ItineraryItem;
import be.uantwerpen.sd.project.model.observer.TripObserver;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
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

    // CONSTRUCTOR (Empty values)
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
    public String getTitle() {
        return title;
    }
    public String getDestination() {
        return destination;
    }
    public LocalDate getStartDate() {
        return startDate;
    }
    public LocalDate getEndDate() {
        return endDate;
    }

    public String getDescription() {
        return description;
    }
    public List<Traveller> getTravellers() {
        return List.copyOf(this.travellers);
    }

    public List<ItineraryItem> getItems() {
        return List.copyOf(items);
    }

    public List<TripObserver> getObservers() {
        return List.copyOf(observers);
    }
    public double getTotalPrice() {
        return totalPrice;
    }

    //SETTERS
    public void setTitle(String title) {
        this.title = title;
    }
    public void setDestination(String destination) {
        this.destination = destination;
    }
    public void setStartDate(LocalDate startDate) {
        this.startDate = startDate;
    }
    public void setEndDate(LocalDate endDate) {
        this.endDate = endDate;
    }
    public void setDescription(String description) {
        this.description = description;
    }

    public void setTravellers(List<Traveller> travellers) {
        this.travellers = new ArrayList<>(travellers);
        this.notifyObservers();
    }
    public void setItems(List<ItineraryItem> items) {
        this.items = new ArrayList<>(items);
        this.notifyObservers();
    }
    public void setObservers(List<TripObserver> observers) {
        this.observers = new ArrayList<>(observers);
        this.notifyObservers();
    }
    public void setTotalPrice(double totalPrice) {
        this.totalPrice = totalPrice;
    }


    // ITEMS
    public void addItem(ItineraryItem item) {
        items.add(item);
        this.notifyObservers();
    } // ook verwittigen van observers!

    public void removeItem(ItineraryItem item) {
        items.remove(item);
        this.notifyObservers();
    }// ook verwittigen van observers

    public void replaceItem(ItineraryItem oldItem, ItineraryItem newItem) {
        int index = items.indexOf(oldItem);
        if (index < 0) {
            throw new IllegalArgumentException("Item not found in trip");
        }
        items.set(index, newItem);
        this.notifyObservers();
    }

    public List<ItineraryItem> getItemsForDay(LocalDate date) {
        if (date.isBefore(startDate) || date.isAfter(endDate)) {
            return new ArrayList<>();
        }
        return items.stream().filter(i -> i.getDateTime().toLocalDate().equals(date)).sorted(Comparator.comparing(ItineraryItem::getDateTime)).toList();
    }


    // TRAVELLERS
    public void addTraveller(Traveller traveller) {
        travellers.add(traveller);
        this.notifyObservers();
    }
    public void removeTraveller(Traveller traveller) {
        travellers.remove(traveller);
        this.notifyObservers();
    }




    public void addObserver(TripObserver o) {
        observers.add(o);
        o.update(this);
    }

    private void notifyObservers() {
        observers.forEach(o -> o.update(this));
    }
}

