package be.uantwerpen.sd.project.model.repository;

import be.uantwerpen.sd.project.model.Traveller;
import be.uantwerpen.sd.project.model.Trip;

import java.util.List;

public class TripRepository {

    private static TripRepository instance;

    private List<Trip> trips;
    private List<Traveller> travellers;

    private TripRepository() {
        // TODO
    }

    public static synchronized TripRepository getInstance() {
        // TODO
        return null;
    }

    public List<Trip> getTrips() {
        // TODO
        return null;
    }

    public List<Traveller> getTravellers() {
        // TODO
        return null;
    }
}
