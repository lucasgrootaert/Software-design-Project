package be.uantwerpen.sd.project.unitTests;

import be.uantwerpen.sd.project.model.Traveller;
import be.uantwerpen.sd.project.model.Trip;
import be.uantwerpen.sd.project.model.repository.TravelEventType;
import be.uantwerpen.sd.project.model.repository.TripRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/*
 * Unit tests for TripRepository (thread-safe Singleton that stores trips and
 * travellers and notifies PropertyChangeListeners).
 * Because all tests share one instance, the repository is emptied before each test.
 */
public class TripRepositoryUTest {
    private TripRepository repository;

    @BeforeEach // runs again before every test
    public void setUp() {
        repository = TripRepository.getInstance();
        for (Trip trip : repository.getTrips()) {
            repository.removeTrip(trip);
        }
        for (Traveller traveller : repository.getTravellers()) {
            repository.removeTraveller(traveller);
        }
    }

    // Every call to getInstance() returns the very same object.
    @Test
    public void getInstance_returnsSameInstance() {
        TripRepository first = TripRepository.getInstance();
        TripRepository second = TripRepository.getInstance();
        assertSame(first,second);
    }

    // A trip can be added to and removed from the repository.
    // Trip is a mock here: TripRepository never calls methods on it, it only stores
    // the reference in a list, so a mock is enough to stand in for a real Trip.
    @Test
    public void addAndRemoveTrips(){
        Trip trip = mock(Trip.class);
        repository.addTrip(trip);
        assertEquals(1, repository.getTrips().size());
        assertTrue(repository.getTrips().contains(trip));
        repository.removeTrip(trip);
        assertEquals(0, repository.getTrips().size());
        assertFalse(repository.getTrips().contains(trip));
    }

    // A traveller can be added to and removed from the repository.
    @Test
    public void addAndRemoveTravellers(){
        Traveller traveller = mock(Traveller.class);
        repository.addTraveller(traveller);
        assertEquals(1, repository.getTravellers().size());
        assertTrue(repository.getTravellers().contains(traveller));
        repository.removeTraveller(traveller);
        assertEquals(0, repository.getTravellers().size());
        assertFalse(repository.getTravellers().contains(traveller));
    }

    // The returned lists are unmodifiable copies, protecting the internal state.
    @Test
    public void getLists_AreNotChangeable(){
        List<Trip> trips = repository.getTrips();
        assertThrows(UnsupportedOperationException.class, ()->{
            trips.add(mock(Trip.class));
        });
        List<Traveller> travellers = repository.getTravellers();
        assertThrows(UnsupportedOperationException.class, ()->{
            travellers.add(mock(Traveller.class));
        });
    }

    // Every add or remove notifies the listener; the call count accumulates.
    @Test
    public void changes_NotifyListener(){
        PropertyChangeListener listener = mock(PropertyChangeListener.class);
        repository.addPropertyChangeListener(listener);
        Trip trip = mock(Trip.class);
        Traveller traveller = mock(Traveller.class);

        repository.addTrip(trip);
        verify(listener, times(1)).propertyChange(any(PropertyChangeEvent.class));

        repository.removeTrip(trip);
        verify(listener, times(2)).propertyChange(any(PropertyChangeEvent.class));

        repository.addTraveller(traveller);
        verify(listener, times(3)).propertyChange(any(PropertyChangeEvent.class));

        repository.removeTraveller(traveller);
        verify(listener, times(4)).propertyChange(any(PropertyChangeEvent.class));

        repository.removePropertyChangeListener(listener);
    }

    // Documents current behaviour: removing an unknown trip still fires an event.
    @Test
    public void removeTrip_FromEmptyList_StillNotifiesListener() {
        PropertyChangeListener listener = mock(PropertyChangeListener.class);
        repository.addPropertyChangeListener(listener);

        assertTrue(repository.getTrips().isEmpty());
        repository.removeTrip(mock(Trip.class));

        verify(listener, times(1)).propertyChange(any(PropertyChangeEvent.class));
        repository.removePropertyChangeListener(listener);
    }

    // A listener that has been removed receives no further events.
    @Test
    public void removedListerner_IsNotNotified(){
        PropertyChangeListener listener = mock(PropertyChangeListener.class);
        repository.addPropertyChangeListener(listener);
        repository.removePropertyChangeListener(listener);
        repository.addTrip(mock(Trip.class));

        assertFalse(repository.getTrips().isEmpty());
        verify(listener, never()).propertyChange(any(PropertyChangeEvent.class));
    }

    // The event carries the given TravelEventType as its new value.
    @Test
    public void fire_SendsCorrectEventType(){
        PropertyChangeListener listener = mock(PropertyChangeListener.class);
        repository.addPropertyChangeListener(listener);
        ArgumentCaptor<PropertyChangeEvent> captor = ArgumentCaptor.forClass(PropertyChangeEvent.class);

        repository.fire(TravelEventType.TRIP_UPDATED);

        verify(listener, times(1)).propertyChange(captor.capture());
        assertEquals(TravelEventType.TRIP_UPDATED, captor.getValue().getNewValue());
        repository.removePropertyChangeListener(listener);
    }
}
