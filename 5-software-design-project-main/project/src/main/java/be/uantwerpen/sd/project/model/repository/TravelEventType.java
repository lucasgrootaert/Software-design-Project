package be.uantwerpen.sd.project.model.repository;

// Type of change that is sent to the listeners of the TripRepository.
public enum TravelEventType {
    // A trip was added.
    TRIP_ADDED,
    // A trip was removed.
    TRIP_REMOVED,
    // A trip was changed.
    TRIP_UPDATED,
    // A traveller was added.
    TRAVELLER_ADDED,
    // A traveller was removed.
    TRAVELLER_REMOVED,
    // A traveller was changed.
    TRAVELLER_UPDATED,
    // An itinerary item or one of its extras was changed.
    ITEM_CHANGED
}
