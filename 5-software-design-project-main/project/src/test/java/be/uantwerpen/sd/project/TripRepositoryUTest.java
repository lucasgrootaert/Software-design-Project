package be.uantwerpen.sd.project;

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
 * Testklasse ==> TripRepository

 */
public class TripRepositoryUTest {
    private TripRepository repository;

    @BeforeEach // draait voor elke test opnieuw
    public void setUp() {
        repository = TripRepository.getInstance();
        for (Trip trip : repository.getTrips()) {
            repository.removeTrip(trip);
        }
        for (Traveller traveller : repository.getTravellers()) {
            repository.removeTraveller(traveller);
        }
    }

    @Test
    public void getInstance_returnsSameInstance() {
        TripRepository first = TripRepository.getInstance();
        TripRepository second = TripRepository.getInstance();
        assertSame(first,second);
    }

    @Test
    public void addAndRemoveTrips(){
        Trip trip = new Trip();
        repository.addTrip(trip);
        assertEquals(1, repository.getTrips().size());
        assertTrue(repository.getTrips().contains(trip));
        repository.removeTrip(trip);
        assertEquals(0, repository.getTrips().size());
        assertFalse(repository.getTrips().contains(trip));
    }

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

    @Test
    public void getLists_AreNotChangeable(){
        List<Trip> trips = repository.getTrips();
        assertThrows(UnsupportedOperationException.class, ()->{
            trips.add(new Trip());
        });
        List<Traveller> travellers = repository.getTravellers();
        assertThrows(UnsupportedOperationException.class, ()->{
            travellers.add(mock(Traveller.class));
        });
    }

    @Test
    public void changes_NotifyListener(){
        PropertyChangeListener listener = mock(PropertyChangeListener.class);
        repository.addPropertyChangeListener(listener);
        Trip trip = new Trip();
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

    @Test
    public void removeTrip_FromEmptyList_StillNotifiesListener() {
        PropertyChangeListener listener = mock(PropertyChangeListener.class);
        repository.addPropertyChangeListener(listener);

        assertTrue(repository.getTrips().isEmpty());
        repository.removeTrip(new Trip());

        verify(listener, times(1)).propertyChange(any(PropertyChangeEvent.class));
        repository.removePropertyChangeListener(listener);
    }

    @Test
    public void removedListerner_IsNotNotified(){
        PropertyChangeListener listener = mock(PropertyChangeListener.class);
        repository.addPropertyChangeListener(listener);
        repository.removePropertyChangeListener(listener);
        repository.addTrip(new Trip());

        assertFalse(repository.getTrips().isEmpty());
        verify(listener, never()).propertyChange(any(PropertyChangeEvent.class));
    }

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
