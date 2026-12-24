package be.uantwerpen.sd.project.model.repository;

import be.uantwerpen.sd.project.model.Traveller;
import be.uantwerpen.sd.project.model.Trip;

import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;
import java.util.List;
import java.util.ArrayList;

// Central storage of all trips and travellers (thread-safe Singleton).
// Listeners are notified of every change through PropertyChangeSupport.
public class TripRepository {
    private static volatile TripRepository instance;
    private final PropertyChangeSupport pcs = new PropertyChangeSupport(this);
    private List<Trip> trips = new ArrayList<>();
    private List<Traveller> travellers = new ArrayList<>();

    // Private constructor: instances can only be created inside this class.
    private TripRepository() {}

    // Returns the single instance. Double-checked locking with a volatile field keeps
    // this thread safe without locking on every call.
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


    // Returns an unmodifiable copy of all trips.
    public List<Trip> getTrips() {
        return List.copyOf(trips);
    }

    // Returns an unmodifiable copy of all travellers.
    public List<Traveller> getTravellers() {
        return List.copyOf(travellers);
    }

    // Stores a trip and notifies the listeners.
    public void addTrip(Trip trip) {
        this.trips.add(trip);
        fire(TravelEventType.TRIP_ADDED);
    }

    // Stores a traveller and notifies the listeners.
    public void addTraveller(Traveller traveller) {
        this.travellers.add(traveller);
        fire(TravelEventType.TRAVELLER_ADDED);
    }

    // Removes a trip and notifies the listeners.
    public void removeTrip(Trip trip) {
        this.trips.remove(trip);
        fire(TravelEventType.TRIP_REMOVED);
    }

    // Removes a traveller and notifies the listeners.
    public void removeTraveller(Traveller traveller) {
        this.travellers.remove(traveller);
        fire(TravelEventType.TRAVELLER_REMOVED);
    }

    // Registers a listener.
    public void addPropertyChangeListener(PropertyChangeListener l) {
        pcs.addPropertyChangeListener(l);
    }

    // Unregisters a listener.
    public void removePropertyChangeListener(PropertyChangeListener l) {
        pcs.removePropertyChangeListener(l);
    }

    // Sends an event of the given type to all listeners.
    public void fire(TravelEventType evt) {
        pcs.firePropertyChange("travel", null, evt);
    }

}
