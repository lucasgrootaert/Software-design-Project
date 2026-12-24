package be.uantwerpen.sd.project;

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
 * Testklasse ==> Trip.

 * Trip is het centrale model-object van de applicatie
 * - reisgegevens(titel, bestemming, periode, prijs)
 * - de lijst van travellers en itinerary-items
 * - implementeert Observer-patroon
 *
 * zeker zijn dat:
 *   1) de defensieve kopieën van lijsten (getTravellers/getItems/getObservers) werken,
 *      zodat niemand van buitenaf de interne state van Trip kan corrumperen;
 *
 *   2) de observers effectief verwittigd worden bij elke wijziging (addItem, removeItem,
 *      addTraveller, removeTraveller, setTravellers, setItems, setObservers);
 *
 *   3) de business-logica zoals getItemsForDay (filteren + sorteren per dag) en
 *      replaceItem (met foutafhandeling) correct werkt.

 */
public class TripUTest {
    private Trip trip;

    @BeforeEach // draait voor elke test opnieuw
    public void setUp() {
        trip = new Trip();
        trip.setStartDate(LocalDate.of(2027, 5, 1));
        trip.setEndDate(LocalDate.of(2027, 5, 7));
    }

    // Kleine helper
    private ItineraryItem createItem(LocalDateTime dateTime) {
        ItineraryItem item = mock(ItineraryItem.class);
        when(item.getDateTime()).thenReturn(dateTime);
        return item;
    }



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
    @Test
    void setTravellers_makesCopy_Test() {
        List<Traveller> originaleLijst = new ArrayList<>();
        originaleLijst.add(mock(Traveller.class));

        trip.setTravellers(originaleLijst);
        originaleLijst.add(mock(Traveller.class));

        // De trip mag niet beïnvloed zijn door de latere wijziging aan originaleLijst.
        assertEquals(1, trip.getTravellers().size());
    }
    @Test
    void setItems_makesCopy_Test(){
        List<ItineraryItem> items = new ArrayList<>();
        items.add(createItem(LocalDateTime.of(2027, 5, 1, 10, 30)));
        trip.setItems(items); // makes copy of the list
        items.add(createItem( LocalDateTime.of(2027, 5, 7, 0, 30)));
        assertEquals(1, trip.getItems().size());
    }
    @Test
    void setObservers_ImmediateUpdate_Test() {
        List<TripObserver> observers = new ArrayList<>();
        TripObserver observer = mock(TripObserver.class);
        observers.add(observer);
        trip.setObservers(observers);//verwittigd alle observers

        verify(observer, times(1)).update(trip);
        assertTrue(trip.getObservers().contains(observer));
    }


    // ITEMS TESTS
    @Test
    void addItem_TEst() {
        ItineraryItem item = createItem(LocalDateTime.of(2027, 5, 2, 10, 0));
        trip.addItem(item);

        assertEquals(1, trip.getItems().size());
        assertTrue(trip.getItems().contains(item));
    }
    @Test
    void removeItem_Test() {
        ItineraryItem item = createItem(LocalDateTime.of(2027, 5, 2, 10, 0));
        trip.addItem(item);

        trip.removeItem(item);

        assertTrue(trip.getItems().isEmpty());
    }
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
    @Test
    void replaceItem_Exception_Test() {
        ItineraryItem nietToegevoegdItem = createItem(LocalDateTime.of(2027, 5, 2, 10, 0));
        ItineraryItem nieuwItem = createItem(LocalDateTime.of(2027, 5, 2, 14, 0));

        assertThrows(IllegalArgumentException.class,
                () -> trip.replaceItem(nietToegevoegdItem, nieuwItem));
    }
    @Test
    void getItemsForDay_Test() {
        // WAAROM: deze methode wordt gebruikt voor het "dagoverzicht" in de UI. Ze moet
        // zowel filteren (enkel items van de gevraagde dag) als sorteren (chronologisch),
        // ongeacht in welke volgorde de items werden toegevoegd.
        ItineraryItem namiddagItem = createItem(LocalDateTime.of(2027, 5, 2, 14, 0));
        ItineraryItem ochtendItem = createItem( LocalDateTime.of(2027, 5, 2, 9, 0));
        ItineraryItem andereDagItem = createItem( LocalDateTime.of(2027, 5, 3, 9, 0));

        // Bewust in "verkeerde" volgorde toevoegen om de sortering  te testen.
        trip.addItem(namiddagItem);
        trip.addItem(ochtendItem);
        trip.addItem(andereDagItem);

        List<ItineraryItem> itemsVanDag2Mei = trip.getItemsForDay(LocalDate.of(2027, 5, 2));

        assertEquals(2, itemsVanDag2Mei.size());
        assertEquals(ochtendItem, itemsVanDag2Mei.get(0));
        assertEquals(namiddagItem, itemsVanDag2Mei.get(1));
    }
    @Test
    void getItemsForDay_OutsideTripPeriod_Test() {
        ItineraryItem item = createItem( LocalDateTime.of(2027, 5, 2, 10, 0));
        trip.addItem(item);

        assertTrue(trip.getItemsForDay(LocalDate.of(2027, 4, 30)).isEmpty());
        assertTrue(trip.getItemsForDay(LocalDate.of(2027, 5, 8)).isEmpty());
    }
    @Test
    void getItems_IsNotChangeable_Test() {
        trip.addItem(createItem( LocalDateTime.of(2027, 5, 2, 10, 0)));

        List<ItineraryItem> items = trip.getItems();
        assertThrows(UnsupportedOperationException.class,
                () -> items.add(createItem(LocalDateTime.of(2027, 5, 2, 14, 0))));
    }




   // TRAVELLERS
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
    @Test
    void getTravellers_IsNotChangeable_TEst() {
        trip.addTraveller(mock(Traveller.class));

        List<Traveller> travellers = trip.getTravellers(); // we get a copy off --> not changeable !
        assertThrows(UnsupportedOperationException.class,
                () -> travellers.add(mock(Traveller.class)));
    }





    // OBSERVER
    @Test
    void addObserver_ImmediateUpdate_Test() {
        // We gebruiken hier een Mockito mock enkel geïnteresseerd zijn in HOE VAAK en WAARMEE update() aangeroepen
        // wordt, niet in een echte implementatie van TripObserver
        TripObserver observer = mock(TripObserver.class);

        trip.addObserver(observer); // verwittigd enkel nieuwe observer

        verify(observer, times(1)).update(trip);
        assertTrue(trip.getObservers().contains(observer));
    }
    @Test
    void getObservers_IsNotChangeable() {
        TripObserver observer1 = mock(TripObserver.class);
        TripObserver observer2 = mock(TripObserver.class);
        trip.addObserver(observer1);

        List<TripObserver> observers = trip.getObservers();
        assertThrows(UnsupportedOperationException.class,
                () -> observers.add(observer2));
    }
    @Test
    void ChangesInTrip_NotifyAllObservers_Test() {
        //  dit is de kern van het Observer-patroon in Trip
        TripObserver observer = mock(TripObserver.class);
        trip.addObserver(observer); // telt al als 1de oproep

        trip.addItem(createItem(LocalDateTime.of(2027, 5, 2, 10, 0)));
        trip.setItems(trip.getItems());
        trip.replaceItem(trip.getItems().get(0), createItem(LocalDateTime.of(2027, 5, 2, 14, 0)));
        trip.removeItem(trip.getItems().get(0));

        trip.addTraveller(mock(Traveller.class));
        trip.removeTraveller(trip.getTravellers().get(0));
        trip.setTravellers(trip.getTravellers());

        // 1 (addObserver) + 7 changes = 8keer verwittigd
        verify(observer, times(8)).update(trip);
    }
}
