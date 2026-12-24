package be.uantwerpen.sd.project.model.observer;

import be.uantwerpen.sd.project.model.Trip;

// Observer interface (Observer pattern) for objects that react to changes in a Trip.
public interface TripObserver {

    // Called by the trip when it changes.
    void update(Trip trip);
}
