package be.uantwerpen.sd.project.unitTests;

import be.uantwerpen.sd.project.model.Traveller;
import be.uantwerpen.sd.project.model.Trip;
import be.uantwerpen.sd.project.model.itinerary.ItineraryItem;
import be.uantwerpen.sd.project.model.observer.TripObserver;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/*
 * Test class ==> Trip.

 * Trip is the central model object of the application
 * - trip details (title, destination, period, price)
 * - the list of travellers and itinerary items
 * - implements the Observer pattern
 *
 * make sure that:
 *   1) the defensive copies of lists (getTravellers/getItems/getObservers) work,
 *      so nobody can corrupt the internal state of Trip from outside;
 *
 *   2) the observers are actually notified on every change (addItem, removeItem,
 *      addTraveller, removeTraveller, setTravellers, setItems, setObservers);
 *
 *   3) business logic such as getItemsForDay (filter + sort per day) and
 *      replaceItem (with error handling) works correctly.

 */
public class TripUTest {
    private Trip trip;

    @BeforeEach // runs again before every test
    public void setUp() {
        trip = new Trip();
        trip.setStartDate(LocalDate.of(2027, 5, 1));
        trip.setEndDate(LocalDate.of(2027, 5, 7));
    }

    // Small helper
    private ItineraryItem createItem(LocalDateTime dateTime) {
        ItineraryItem item = mock(ItineraryItem.class);
        when(item.getDateTime()).thenReturn(dateTime);
        return item;
    }

    // A new trip starts with empty values and empty lists.
    @Test
    void newTrip_hasEmptyDefaultValues() {
        Trip verseTrip = new Trip();
        assertEquals("", verseTrip.getTitle());
        assertEquals("", verseTrip.getDestination());
        assertEquals("", verseTrip.getDescription());
        assertEquals(0.0, verseTrip.getTotalPrice());
        assertTrue(verseTrip.getTravellers().isEmpty());
        assertTrue(verseTrip.getItems().isEmpty());
        assertTrue(verseTrip.getObservers().isEmpty());
    }

    // The setters store the values that the getters return.
    @Test
    void setterTest() {
        trip.setTitle("Rondreis Japan");
        trip.setDestination("Japan");
        trip.setDescription("Twee weken door Tokio");
        trip.setTotalPrice(1999.99);

        assertEquals("Rondreis Japan", trip.getTitle());
        assertEquals("Japan", trip.getDestination());
        assertEquals("Twee weken door Tokio", trip.getDescription());
        assertEquals(1999.99, trip.getTotalPrice());
        assertEquals(LocalDate.of(2027, 5, 1), trip.getStartDate());
        assertEquals(LocalDate.of(2027, 5, 7), trip.getEndDate());
    }

    // Changing the original list afterwards does not affect the travellers of the trip.
    @Test
    void setTravellers_makesCopy_Test() {
        List<Traveller> originaleLijst = new ArrayList<>();
        originaleLijst.add(mock(Traveller.class));

        trip.setTravellers(originaleLijst);
        originaleLijst.add(mock(Traveller.class));

        // The trip must not be affected by the later change to originaleLijst.
        assertEquals(1, trip.getTravellers().size());
    }

    // Changing the original list afterwards does not affect the items of the trip.
    @Test
    void setItems_makesCopy_Test(){
        List<ItineraryItem> items = new ArrayList<>();
        items.add(createItem(LocalDateTime.of(2027, 5, 1, 10, 30)));
        trip.setItems(items); // makes copy of the list
        items.add(createItem( LocalDateTime.of(2027, 5, 7, 0, 30)));
        assertEquals(1, trip.getItems().size());
    }

    // Observers set as a list are updated immediately.
    @Test
    void setObservers_ImmediateUpdate_Test() {
        List<TripObserver> observers = new ArrayList<>();
        TripObserver observer = mock(TripObserver.class);
        observers.add(observer);
        trip.setObservers(observers);// notifies all observers

        verify(observer, times(1)).update(trip);
        assertTrue(trip.getObservers().contains(observer));
    }


    // ITEMS TESTS
    // An added item is part of the trip.
    @Test
    void addItem_Test() {
        ItineraryItem item = createItem(LocalDateTime.of(2027, 5, 2, 10, 0));
        trip.addItem(item);

        assertEquals(1, trip.getItems().size());
        assertTrue(trip.getItems().contains(item));
    }

    // A removed item is no longer part of the trip.
    @Test
    void removeItem_Test() {
        ItineraryItem item = createItem(LocalDateTime.of(2027, 5, 2, 10, 0));
        trip.addItem(item);

        trip.removeItem(item);

        assertTrue(trip.getItems().isEmpty());
    }

    // Replacing swaps the old item for the new one.
    @Test
    void replaceItem_Test() {
        ItineraryItem oudItem = createItem(LocalDateTime.of(2027, 5, 2, 10, 0));
        ItineraryItem nieuwItem = createItem(LocalDateTime.of(2027, 5, 2, 14, 0));
        trip.addItem(oudItem);

        trip.replaceItem(oudItem, nieuwItem);

        assertEquals(1, trip.getItems().size());
        assertTrue(trip.getItems().contains(nieuwItem));
        assertFalse(trip.getItems().contains(oudItem));
    }

    // Replacing an item that is not in the trip throws an exception.
    @Test
    void replaceItem_Exception_Test() {
        ItineraryItem nietToegevoegdItem = createItem(LocalDateTime.of(2027, 5, 2, 10, 0));
        ItineraryItem nieuwItem = createItem(LocalDateTime.of(2027, 5, 2, 14, 0));

        assertThrows(IllegalArgumentException.class,
                () -> trip.replaceItem(nietToegevoegdItem, nieuwItem));
    }

    // Only the items of the requested day are returned, in chronological order.
    @Test
    void getItemsForDay_Test() {
        // WHY: this method is used for the "day overview" in the UI. It must
        // both filter (only items of the requested day) and sort (chronologically),
        // regardless of the order in which the items were added.
        ItineraryItem namiddagItem = createItem(LocalDateTime.of(2027, 5, 2, 14, 0));
        ItineraryItem ochtendItem = createItem( LocalDateTime.of(2027, 5, 2, 9, 0));
        ItineraryItem andereDagItem = createItem( LocalDateTime.of(2027, 5, 3, 9, 0));

        // Deliberately added in the "wrong" order to test the sorting.
        trip.addItem(namiddagItem);
        trip.addItem(ochtendItem);
        trip.addItem(andereDagItem);

        List<ItineraryItem> itemsVanDag2Mei = trip.getItemsForDay(LocalDate.of(2027, 5, 2));

        assertEquals(2, itemsVanDag2Mei.size());
        assertEquals(ochtendItem, itemsVanDag2Mei.get(0));
        assertEquals(namiddagItem, itemsVanDag2Mei.get(1));
    }

    // Days outside the trip period give an empty list.
    @Test
    void getItemsForDay_OutsideTripPeriod_Test() {
        ItineraryItem item = createItem( LocalDateTime.of(2027, 5, 2, 10, 0));
        trip.addItem(item);

        assertTrue(trip.getItemsForDay(LocalDate.of(2027, 4, 30)).isEmpty());
        assertTrue(trip.getItemsForDay(LocalDate.of(2027, 5, 8)).isEmpty());
    }

    // The returned item list cannot be modified.
    @Test
    void getItems_IsNotChangeable_Test() {
        trip.addItem(createItem( LocalDateTime.of(2027, 5, 2, 10, 0)));

        List<ItineraryItem> items = trip.getItems();
        assertThrows(UnsupportedOperationException.class,
                () -> items.add(createItem(LocalDateTime.of(2027, 5, 2, 14, 0))));
    }


   // TRAVELLERS
    // Travellers can be added to and removed from the trip.
    @Test
    void AddAndRemove_Traveller() {
        Traveller anna = mock(Traveller.class);
        Traveller bram = mock(Traveller.class);

        trip.addTraveller(anna);
        trip.addTraveller(bram);

        assertEquals(2, trip.getTravellers().size());
        assertTrue(trip.getTravellers().contains(anna));

        trip.removeTraveller(anna);

        assertEquals(1, trip.getTravellers().size());
        assertFalse(trip.getTravellers().contains(anna));
        assertTrue(trip.getTravellers().contains(bram));
    }

    // The returned traveller list cannot be modified.
    @Test
    void getTravellers_IsNotChangeable_TEst() {
        trip.addTraveller(mock(Traveller.class));

        List<Traveller> travellers = trip.getTravellers(); // we get a copy --> not changeable!
        assertThrows(UnsupportedOperationException.class,
                () -> travellers.add(mock(Traveller.class)));
    }


    // OBSERVER
    // A new observer is updated immediately.
    @Test
    void addObserver_ImmediateUpdate_Test() {
        // We use a Mockito mock here because we are only interested in HOW OFTEN and WITH WHAT update() is called,
        // not in a real implementation of TripObserver
        TripObserver observer = mock(TripObserver.class);

        trip.addObserver(observer); // notifies only the new observer

        verify(observer, times(1)).update(trip);
        assertTrue(trip.getObservers().contains(observer));
    }

    // The returned observer list cannot be modified.
    @Test
    void getObservers_IsNotChangeable() {
        TripObserver observer1 = mock(TripObserver.class);
        TripObserver observer2 = mock(TripObserver.class);
        trip.addObserver(observer1);

        List<TripObserver> observers = trip.getObservers();
        assertThrows(UnsupportedOperationException.class,
                () -> observers.add(observer2));
    }

    // Every change to items or travellers notifies the observers.
    @Test
    void ChangesInTrip_NotifyAllObservers_Test() {
        // this is the core of the Observer pattern in Trip
        TripObserver observer = mock(TripObserver.class);
        trip.addObserver(observer); // already counts as the 1st call

        trip.addItem(createItem(LocalDateTime.of(2027, 5, 2, 10, 0)));
        trip.setItems(trip.getItems());
        trip.replaceItem(trip.getItems().get(0), createItem(LocalDateTime.of(2027, 5, 2, 14, 0)));
        trip.removeItem(trip.getItems().get(0));

        trip.addTraveller(mock(Traveller.class));
        trip.removeTraveller(trip.getTravellers().get(0));
        trip.setTravellers(trip.getTravellers());

        // 1 (addObserver) + 7 changes = notified 8 times
        verify(observer, times(8)).update(trip);
    }
}
