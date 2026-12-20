package be.uantwerpen.sd.project.model.repository;

import be.uantwerpen.sd.project.model.Traveller;
import be.uantwerpen.sd.project.model.Trip;

import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;
import java.util.List;
import java.util.ArrayList;

public class TripRepository {
    private static volatile TripRepository instance;
    private final PropertyChangeSupport pcs = new PropertyChangeSupport(this);
    private List<Trip> trips = new ArrayList<>();
    private List<Traveller> travellers = new ArrayList<>();

    private TripRepository() {}

    public static TripRepository getInstance() {
        if (instance == null) {
            synchronized (TripRepository.class) {
                if (instance == null) {
                    instance = new TripRepository();
                }
            }
        }
        return instance;
    }


    public List<Trip> getTrips() {
        return List.copyOf(trips);
    }
    public List<Traveller> getTravellers() {
        return List.copyOf(travellers);
    }

    public void addTrip(Trip trip) {
        this.trips.add(trip);
        fire(TravelEventType.TRIP_ADDED);
    }
    public void addTraveller(Traveller traveller) {
        this.travellers.add(traveller);
        fire(TravelEventType.TRAVELLER_ADDED);
    }
    public void removeTrip(Trip trip) {
        this.trips.remove(trip);
        fire(TravelEventType.TRIP_REMOVED);
    }
    public void removeTraveller(Traveller traveller) {
        this.travellers.remove(traveller);
        fire(TravelEventType.TRAVELLER_REMOVED);
    }

    public void addPropertyChangeListener(PropertyChangeListener l) {
        pcs.addPropertyChangeListener(l);
    }
    public void removePropertyChangeListener(PropertyChangeListener l) {
        pcs.removePropertyChangeListener(l);
    }
    public void fire(TravelEventType evt) {
        pcs.firePropertyChange("travel", null, evt);
    }



}
