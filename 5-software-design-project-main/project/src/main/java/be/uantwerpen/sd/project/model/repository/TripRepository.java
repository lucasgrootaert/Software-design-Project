package be.uantwerpen.sd.project.model.repository;

import be.uantwerpen.sd.project.model.Traveller;
import be.uantwerpen.sd.project.model.Trip;

import java.util.List;
import java.util.ArrayList;

public class TripRepository {
    private static TripRepository instance;

    private List<Trip> trips = new ArrayList<>();
    private List<Traveller> travellers = new ArrayList<>();

    private TripRepository() {}

    public void addTrip(Trip trip) {
        this.trips.add(trip);
    }
    public void addTraveller(Traveller traveller) {
        this.travellers.add(traveller);
    }
    public void removeTrip(Trip trip) {
        this.trips.remove(trip);
    }
    public void removeTraveller(Traveller traveller) {
        this.travellers.remove(traveller);
    }

    public static synchronized TripRepository getInstance() {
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
}
