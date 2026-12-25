package be.uantwerpen.sd.project.integrationTests;

import be.uantwerpen.sd.project.controller.TravelController;
import be.uantwerpen.sd.project.model.ItemType;
import be.uantwerpen.sd.project.model.Traveller;
import be.uantwerpen.sd.project.model.Trip;
import be.uantwerpen.sd.project.model.repository.TripRepository;
import be.uantwerpen.sd.project.view.RenderPort;
import be.uantwerpen.sd.project.view.View;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/*
 * Integration test for View.
 *
 * WHY an integration test next to TravelControllerITest?
 * TravelControllerITest tests the controller and the model. This class adds the layer above:
 * it tests the COOPERATION between View, TravelController, TripRepository and the model,
 * so the whole MVC chain. We call the methods of the View, exactly as the UI would do
 * after a click, and check both the model and what is sent to the screen.
 *
 * Only the RenderPort is mocked. It is the contract with the real screen (TravelView),
 * so JavaFX is not needed. With verify() we check what the View wants to show.
 *
 * IMPORTANT to know when reading: TripRepository.getInstance() is a SINGLETON.
 * All tests share the same list of trips/travellers and the same list of listeners.
 * That is why tearDown() removes the View as listener and deletes all trips and
 * travellers after every test.
 */
public class ViewITest {
    private TravelController controller;
    private TripRepository repository;
    private RenderPort ui;
    private View view;

    @BeforeEach
    public void setUp() {
        controller = new TravelController();
        repository = TripRepository.getInstance();
        ui = mock(RenderPort.class);
        view = new View(controller, repository, ui);
        clearInvocations(ui); // ignore the calls made by the View constructor
    }

    @AfterEach
    public void tearDown() { // needed because of the singleton
        repository.removePropertyChangeListener(view);

        // loop over a copy: deleteTrip changes the original list
        List<Trip> trips = new ArrayList<>(controller.getTrips());
        for (Trip trip : trips) {
            controller.deleteTrip(trip);
        }
        List<Traveller> travellers = new ArrayList<>(controller.getTravellers());
        for (Traveller traveller : travellers) {
            controller.deleteTraveller(traveller);
        }
    }

    // helper methods for test data

    // A trip with one hotel of 100 euro, already selected in the View.
    private Trip createTripWithHotel() {
        Trip trip = controller.createTrip("City vacation", "Barcelona", LocalDate.of(2027, 1, 15), LocalDate.of(2027, 1, 21), "City trip in Barcelona");
        controller.addItem(trip, "Hotel", LocalDateTime.of(2027, 1, 16, 15, 0), ItemType.ACCOMMODATION, "Barcelona", "Hotel Barcelona", 100.00);
        view.onTripSelected(trip);
        clearInvocations(ui); // only count the calls made by the test itself
        return trip;
    }


    // =====================================================================================
    // SCENARIO 1: the View reacts to changes in the model (MVC Observer)
    // =====================================================================================

    // Selecting a trip shows its details and enables the actions.
    @Test
    public void onTripSelected_ShowsDetails_Test() {
        Trip trip = controller.createTrip("City vacation", "Barcelona", LocalDate.of(2027, 1, 15), LocalDate.of(2027, 1, 21), "City trip in Barcelona");
        clearInvocations(ui);
        view.onTripSelected(trip);
        verify(ui).showTotalPrice(0); // a new trip has no items yet
        verify(ui).setActionsEnabled(true);
    }

    // We only call the controller, yet the View shows the new price: it listens to the repository.
    @Test
    public void addItem_ViewShowsNewTotalPrice_Test() {
        Trip trip = controller.createTrip("City vacation", "Barcelona", LocalDate.of(2027, 1, 15), LocalDate.of(2027, 1, 21), "City trip in Barcelona");
        view.onTripSelected(trip);
        clearInvocations(ui);
        controller.addItem(trip, "Hotel", LocalDateTime.of(2027, 1, 16, 15, 0), ItemType.ACCOMMODATION, "Barcelona", "Hotel Barcelona", 100.00);
        verify(ui).showTotalPrice(100.00); // the View was refreshed through the listener
    }


    // =====================================================================================
    // SCENARIO 2: trips
    // =====================================================================================

    // A valid trip is stored, shown, and the input fields are cleared.
    @Test
    public void onAddTrip_ValidInput_AddsAndShowsTrip_Test() {
        int before = controller.getTrips().size();
        view.onAddTrip("City vacation", "Barcelona",LocalDate.of(2027, 1, 15), LocalDate.of(2027, 1, 21), "City trip in Barcelona");
        assertEquals(before + 1, controller.getTrips().size());
        verify(ui).showTrips(controller.getTrips());
        verify(ui).clearInputs();
    }

    // Editing a trip changes the stored data without an error.
    @Test
    public void onEditTrip_ValidInput_UpdatesTrip_Test() {
        Trip trip = createTripWithHotel();
        view.onEditTrip(trip, "Summer vacation", "Madrid", LocalDate.of(2027, 1, 15), LocalDate.of(2027, 1, 21), "City trip in Madrid");
        assertEquals("Summer vacation", trip.getTitle());
        assertEquals("Madrid", trip.getDestination());
        verify(ui, never()).showError(anyString());
    }

    // Deleting the selected trip removes it and disables the actions.
    @Test
    public void onDeleteTrip_SelectedTrip_DisablesActions_Test() {
        Trip trip = createTripWithHotel();
        view.onDeleteTrip(trip);
        assertFalse(controller.getTrips().contains(trip));
        verify(ui).setActionsEnabled(false); // the deleted trip was selected
    }

    // A standard holiday is built (Builder pattern) and added to the trips.
    @Test
    public void onCreateStandardHoliday_Beach_AddsTrip_Test() {
        int before = controller.getTrips().size();
        view.onCreateStandardHoliday("Beach");
        assertEquals(before + 1, controller.getTrips().size());
    }


    // =====================================================================================
    // SCENARIO 3: travellers
    // =====================================================================================

    // The age is typed as text, converted, and the traveller is stored.
    @Test
    public void onAddTraveller_ValidInput_AddsTraveller_Test() {
        int before = controller.getTravellers().size();
        view.onAddTraveller("Simon","04","25","Belgium","xx");
        assertEquals(before + 1, controller.getTravellers().size());
        verify(ui).showTravellers(controller.getTravellers());
        verify(ui).clearTravellerInputs();
    }

    // Editing a traveller changes the stored data.
    @Test
    public void onEditTraveller_ValidInput_UpdatesTraveller_Test() {
        Traveller traveller = controller.createTraveller("Simon", "0477", 25, "Belgium", "xx");
        view.onEditTraveller(traveller, "Lucas", "0487", "26", "Belgium", "yx");
        assertEquals("Lucas", traveller.getName());
        assertEquals(26, traveller.getAge());
        verify(ui, never()).showError(anyString());
    }

    // Removing a traveller from a trip keeps the traveller in the system.
    @Test
    public void onAssignAndRemoveTraveller_UpdatesTripOnly_Test() {
        Trip trip = createTripWithHotel();
        Traveller traveller = controller.createTraveller("Simon", "04", 25, "Belgium", "xx");
        view.onAssignTraveller(traveller);
        assertTrue(trip.getTravellers().contains(traveller));
        view.onRemoveTravellerFromTrip(traveller);
        assertFalse(trip.getTravellers().contains(traveller));
        assertTrue(controller.getTravellers().contains(traveller)); // still in the system
    }

    // Deleting a traveller removes it from the trip and from the system.
    @Test
    public void onDeleteTraveller_RemovesFromTripAndSystem_Test() {
        Trip trip = createTripWithHotel();
        Traveller traveller = controller.createTraveller("Simon", "0477", 25, "Belgium", "xx");
        view.onAssignTraveller(traveller);
        view.onDeleteTraveller(traveller);
        assertFalse(trip.getTravellers().contains(traveller));
        assertFalse(controller.getTravellers().contains(traveller));
    }


    // =====================================================================================
    // SCENARIO 4: itinerary items and day overview
    // =====================================================================================

    // Text input for time and price is converted and the item is added.
    @Test
    public void onAddItem_ValidInput_AddsItem_Test() {
        Trip trip = createTripWithHotel();
        view.onAddItem("Museum", LocalDate.of(2027, 1, 17), "10:00", ItemType.ACTIVITY, "Barcelona", "Tour", "20");
        assertEquals(2, trip.getItems().size());
        verify(ui).showTotalPrice(120);
        verify(ui).clearItemInputs();
    }

    // Editing an item updates its data and the total price.
    @Test
    public void onEditItem_ValidInput_UpdatesPrice_Test() {
        Trip trip = createTripWithHotel();
        view.onEditItem(trip.getItems().get(0), "Hostel", LocalDate.of(2027, 1, 16), "15:00",
                ItemType.ACCOMMODATION, "Barcelona", "Hostel Barcelona", "80");
        verify(ui).showTotalPrice(80);
        assertEquals("Hostel", trip.getItems().get(0).getTitle());
    }

    // Removing the only item brings the total price back to 0.
    @Test
    public void onRemoveItem_RemovesItemAndPrice_Test() {
        Trip trip = createTripWithHotel();
        view.onRemoveItem(trip.getItems().get(0));
        assertTrue(trip.getItems().isEmpty());
        verify(ui).showTotalPrice(0);
    }

    // The day overview shows the items of the selected day.
    @Test
    public void onDaySelected_ShowsItemsOfThatDay_Test() {
        Trip trip = createTripWithHotel();
        LocalDate day = LocalDate.of(2027, 1, 16); // the day of the hotel
        view.onDaySelected(day);
        verify(ui).showDayOverview(day, trip.getItemsForDay(day));
    }


    // =====================================================================================
    // SCENARIO 5: extras (Decorator) and pricing (Strategy)
    // =====================================================================================

    // Selecting a hotel offers both extras; it has none yet.
    @Test
    public void onItemSelected_Hotel_ShowsExtras_Test() {
        Trip trip = createTripWithHotel();
        view.onItemSelected(trip.getItems().get(0));
        verify(ui).showAvailableExtras(List.of("breakfast", "insurance"));
        verify(ui).showItemExtras(List.of());
    }

    // Two extras are stacked on one hotel and both count in the price.
    @Test
    public void onAddExtra_BreakfastAndInsurance_UpdatesPrice_Test() {
        Trip trip = createTripWithHotel();
        view.onAddExtra(trip.getItems().get(0), "breakfast");
        // get the item again: the decorator replaced it in the trip
        view.onAddExtra(trip.getItems().get(0), "insurance");
        verify(ui).showTotalPrice(120); // 100 + 5 + 15
        assertEquals(2, trip.getItems().get(0).getExtras().size());
    }

    // Removing one extra keeps the other one.
    @Test
    public void onRemoveExtra_Breakfast_KeepsInsurance_Test() {
        Trip trip = createTripWithHotel();
        view.onAddExtra(trip.getItems().get(0), "breakfast");
        view.onAddExtra(trip.getItems().get(0), "insurance");
        clearInvocations(ui);
        view.onRemoveExtra(trip.getItems().get(0), "breakfast");
        verify(ui).showTotalPrice(115);
        assertEquals(List.of("insurance"), trip.getItems().get(0).getExtras());
    }

    // Per person: the total is divided by the number of travellers.
    @Test
    public void onChangePricingStrategy_PerPerson_DividesPrice_Test() {
        Trip trip = createTripWithHotel();
        // create through the controller: only registered travellers can be assigned
        Traveller traveller = controller.createTraveller("Simon", "0477", 25, "Belgium", "xx");
        Traveller traveller1 = controller.createTraveller("Lucas", "0487", 25, "Belgium", "yx");
        view.onAssignTraveller(traveller);
        view.onAssignTraveller(traveller1);
        view.onChangePricingStrategy("Per person");
        verify(ui).showTotalPrice(50);
        verify(ui).showPricingStrategy("Per person");
    }


    // =====================================================================================
    // SCENARIO 6: invalid input must be rejected with an error message
    // =====================================================================================

    // --- Trips ---

    // A trip needs a title.
    @Test
    public void onAddTrip_EmptyTitle_ShowsError_Test() {
        int before = controller.getTrips().size();
        view.onAddTrip("", "Barcelona", LocalDate.of(2027, 1, 15), LocalDate.of(2027, 1, 21), "City trip in Barcelona");
        verify(ui).showError(anyString());
        verify(ui, never()).clearInputs(); // the user keeps what was typed
        assertEquals(before, controller.getTrips().size()); // no trip was added
    }

    // A trip needs a start date.
    @Test
    public void onAddTrip_NoStartDate_ShowsError_Test() {
        int before = controller.getTrips().size();
        view.onAddTrip("City vacation", "Barcelona", null, LocalDate.of(2027, 1, 21), "City trip in Barcelona");
        verify(ui).showError(anyString());
        verify(ui, never()).clearInputs();
        assertEquals(before, controller.getTrips().size());
    }

    // A trip needs an end date.
    @Test
    public void onAddTrip_NoEndDate_ShowsError_Test() {
        int before = controller.getTrips().size();
        view.onAddTrip("City vacation", "Barcelona", LocalDate.of(2027, 1, 15), null, "City trip in Barcelona");
        verify(ui).showError(anyString());
        verify(ui, never()).clearInputs();
        assertEquals(before, controller.getTrips().size());
    }

    // The end date cannot be before the start date.
    @Test
    public void onAddTrip_EndBeforeStart_ShowsError_Test() {
        int before = controller.getTrips().size();
        view.onAddTrip("City vacation", "Barcelona", LocalDate.of(2027, 1, 21), LocalDate.of(2027, 1, 15), "City trip in Barcelona");
        verify(ui).showError(anyString());
        verify(ui, never()).clearInputs();
        assertEquals(before, controller.getTrips().size());
    }

    // The trip cannot be shortened so that an item falls outside of it.
    @Test
    public void onEditTrip_ItemOutsideNewDates_ShowsError_Test() {
        Trip trip = createTripWithHotel();
        view.onEditTrip(trip, "City vacation", "Barcelona", LocalDate.of(2027, 1, 18), LocalDate.of(2027, 1, 21), "City trip in Barcelona");
        verify(ui).showError(anyString());
        assertEquals(LocalDate.of(2027, 1, 15), trip.getStartDate());
    }

    // An unknown standard holiday is refused.
    @Test
    public void onCreateStandardHoliday_Unknown_ShowsError_Test() {
        int before = controller.getTrips().size();
        view.onCreateStandardHoliday("CityTrip");
        verify(ui).showError(anyString());
        assertEquals(before, controller.getTrips().size());
    }

    // --- Travellers ---

    // An age that is not a number is rejected by the View.
    @Test
    public void onAddTraveller_AgeNotANumber_ShowsError_Test() {
        int before = controller.getTravellers().size();
        view.onAddTraveller("Simon", "0477", "abc", "Belgium", "xx");
        verify(ui).showError("Age must be a number");
        verify(ui, never()).clearTravellerInputs();
        assertEquals(before, controller.getTravellers().size());
    }

    // A negative age is refused by the controller.
    @Test
    public void onEditTraveller_NegativeAge_ShowsError_Test() {
        Traveller traveller = controller.createTraveller("Simon", "0477", 25, "Belgium", "xx");
        view.onEditTraveller(traveller, "Simon", "0477", "-1", "Belgium", "xx");
        verify(ui).showError(anyString());
        assertEquals(25, traveller.getAge());
    }

    // A traveller that is not registered cannot be assigned.
    @Test
    public void onAssignTraveller_NotRegistered_ShowsError_Test() {
        Trip trip = createTripWithHotel();
        view.onAssignTraveller(new Traveller("Ghost", "0400", 30, "Belgium", "zz"));
        verify(ui).showError(anyString());
        assertTrue(trip.getTravellers().isEmpty());
    }

    // --- Itinerary items ---

    // An item needs a date.
    @Test
    public void onAddItem_NoDate_ShowsError_Test() {
        Trip trip = createTripWithHotel();
        view.onAddItem("Museum", null, "10:00", ItemType.ACTIVITY, "Barcelona", "Tour", "20");
        verify(ui).showError("Date and type cannot be null");
        assertEquals(1, trip.getItems().size());
    }

    // The time must look like 14:30.
    @Test
    public void onAddItem_WrongTime_ShowsError_Test() {
        Trip trip = createTripWithHotel();
        view.onAddItem("Museum", LocalDate.of(2027, 1, 17), "10u00", ItemType.ACTIVITY, "Barcelona", "Tour", "20");
        verify(ui).showError("Time must look like 14:30");
        assertEquals(1, trip.getItems().size());
    }

    // The price must be a number.
    @Test
    public void onAddItem_PriceNotANumber_ShowsError_Test() {
        Trip trip = createTripWithHotel();
        view.onAddItem("Museum", LocalDate.of(2027, 1, 17), "10:00", ItemType.ACTIVITY, "Barcelona", "Tour", "abc");
        verify(ui).showError("Price must be a number");
        assertEquals(1, trip.getItems().size());
    }

    // A negative price is refused and the item stays unchanged.
    @Test
    public void onEditItem_NegativePrice_ShowsError_Test() {
        Trip trip = createTripWithHotel();
        view.onEditItem(trip.getItems().get(0), "Hotel", LocalDate.of(2027, 1, 16), "15:00",
                ItemType.ACCOMMODATION, "Barcelona", "Hotel Barcelona", "-5");
        verify(ui).showError(anyString());
        assertEquals(100, trip.getTotalPrice());
    }

    // --- Extras and pricing ---

    // The same extra cannot be added twice.
    @Test
    public void onAddExtra_Twice_ShowsError_Test() {
        Trip trip = createTripWithHotel();
        view.onAddExtra(trip.getItems().get(0), "breakfast");
        view.onAddExtra(trip.getItems().get(0), "breakfast");
        verify(ui).showError(anyString());
        assertEquals(105, trip.getTotalPrice());
    }

    // An extra that the item does not have cannot be removed.
    @Test
    public void onRemoveExtra_NotPresent_ShowsError_Test() {
        Trip trip = createTripWithHotel();
        view.onRemoveExtra(trip.getItems().get(0), "breakfast");
        verify(ui).showError(anyString());
    }

    // An unknown pricing strategy is refused.
    @Test
    public void onChangePricingStrategy_Unknown_ShowsError_Test() {
        createTripWithHotel();
        view.onChangePricingStrategy("Free");
        verify(ui).showError(anyString());
    }


    // =====================================================================================
    // BONUS: edge case
    // =====================================================================================

    // Without a selected trip nothing happens and no error is shown.
    @Test
    public void actionsWithoutSelectedTrip_DoNothing_Test() {
        view.onTripSelected(null);
        clearInvocations(ui);
        view.onAddItem("Museum", LocalDate.of(2027, 1, 17), "10:00", ItemType.ACTIVITY, "Barcelona", "Tour", "20");
        view.onChangePricingStrategy("Per person");
        verifyNoInteractions(ui);
    }
}