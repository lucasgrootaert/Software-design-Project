package be.uantwerpen.sd.project.integrationTests;

import be.uantwerpen.sd.project.controller.TravelController;
import be.uantwerpen.sd.project.model.ItemType;
import be.uantwerpen.sd.project.model.Traveller;
import be.uantwerpen.sd.project.model.Trip;
import be.uantwerpen.sd.project.model.itinerary.ItineraryItem;
import be.uantwerpen.sd.project.model.pricing.PerPersonStrategy;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/*
 * Integration test for TravelController.
 *
 * WHY an integration test (as opposed to the unit tests of Trip)?
 * A unit test isolates 1 class (Trip) and tests it apart from the rest. An integration test
 * tests the COOPERATION between several layers: the controller (TravelController), the
 * model classes (Trip, Traveller, ItineraryItem), the repository (TripRepository, a
 * singleton) and the patterns at play between them (Observer -> PriceCalculator,
 * Strategy -> PricingStrategy, Decorator -> ExtraDecorator/BreakfastExtra/InsuranceExtra).
 * So we NEVER call methods on Trip directly to change the price; we always go through
 * the controller, exactly as the real UI would.
 *
 * IMPORTANT to know when reading: TripRepository.getInstance() is a SINGLETON.
 * This means that all test methods in this file (and even in other test files)
 * share the same underlying list of trips/travellers! If we do not clean up after a test,
 * the created trips/travellers stay behind and can make later tests fail
 * (e.g. counts that are no longer correct, or a traveller that happens to be
 * assigned to another trip already). That is why we keep track of what we created in
 * createdTrips/createdTravellers, and clean it up in tearDown() after every test.
 */
public class TravelControllerITest {

    private TravelController travelController;
    private final List<Trip> createdTrips = new ArrayList<>();
    private final List<Traveller> createdTravellers = new ArrayList<>();

    @BeforeEach
    public void setUp() {
        travelController = new TravelController();
    }

    @AfterEach
    public void tearDown() { // needed because of the singleton
        for (Traveller traveller : createdTravellers) {
            travelController.deleteTraveller(traveller);
        }
        for (Trip trip : createdTrips) {
            travelController.deleteTrip(trip);
        }
        createdTravellers.clear();
        createdTrips.clear();
    }

    // helper methods for test data

    private Trip makeTrip(LocalDate start, LocalDate end) {
        Trip trip = travelController.createTrip("Testreis", "Lissabon", start, end, "een test-reis");
        // createTrip: adds an observer to trip (default: sumstrategy)
        createdTrips.add(trip);
        return trip;
    }

    private Traveller makeTraveller(String naam, String paspoort) {
        Traveller traveller = travelController.createTraveller(naam, naam + "@mail.com", 30, "BE", paspoort);
        createdTravellers.add(traveller);
        return traveller;
    }


    // SCENARIO 1: the price follows (Observer + Decorator) __________________________________________________

    @Test
    void scenario1_prijsLooptMeeBijHotelEnOntbijt() {
        // make a trip and add a hotel (100 EUR) --> notifies observer (SumStrategy)
        Trip trip = makeTrip(LocalDate.of(2027, 5, 1), LocalDate.of(2027, 5, 7));
        travelController.addItem(trip, "Hotel", LocalDateTime.of(2027, 5, 1, 15, 0),
                ItemType.ACCOMMODATION, "Lissabon", "overnachting", 100.0);

        assertEquals(100.0, trip.getTotalPrice());

        // add breakfast
        ItineraryItem hotel = trip.getItems().get(0);
        travelController.addExtra(trip, hotel, "breakfast");
        // valid extra? --> wraps item in BreakfastExtra --> replaces old item with new one --> notify observer

        ItineraryItem hotelMetOntbijt = trip.getItems().get(0);
        assertTrue(hotelMetOntbijt.getExtras().contains("breakfast"));
        assertEquals(105.0, trip.getTotalPrice());

        // remove breakfast --> rebuilds the item without breakfast --> replaces old item with new one --> notify observer
        travelController.removeExtra(trip, hotelMetOntbijt, "breakfast");

        ItineraryItem hotelZonderOntbijt = trip.getItems().get(0);
        assertFalse(hotelZonderOntbijt.getExtras().contains("breakfast"));
        assertEquals(100.0, trip.getTotalPrice());
    }


    // SCENARIO 2: changing the pricing strategy______________________________________

    @Test
    void scenario2_prijsPerPersoonWordtGehalveerdBijTweeTravellers() {
        // trip with item of 100 EUR (default strategy = SumStrategy) --> total price = sum of items (independent of #travellers)
        Trip trip = makeTrip(LocalDate.of(2027, 5, 1), LocalDate.of(2027, 5, 7));
        travelController.addItem(trip, "Vlucht", LocalDateTime.of(2027, 5, 1, 8, 0),
                ItemType.TRANSPORT, "Brussel", "vlucht naar Lissabon", 100.0);

        ItineraryItem flight = trip.getItems().get(0);
        travelController.addExtra(trip,flight , "insurance");

        assertEquals(115.0, trip.getTotalPrice());
        assertEquals("Total", travelController.getPricingStrategyName(trip));

        // assign 2 travellers --> notifies observers --> strategy stays the same
        Traveller anna = makeTraveller("Anna", "P-111");
        Traveller bram = makeTraveller("Bram", "P-222");
        travelController.assignTraveller(trip, anna);
        travelController.assignTraveller(trip, bram);
        assertEquals(2, trip.getTravellers().size());
        assertEquals(115.0, trip.getTotalPrice());


        // change to PerPersonStrategy (Strategy pattern)
        travelController.changePricingStrategy(trip, new PerPersonStrategy());// immediately updates calculator

        assertEquals("Per person", travelController.getPricingStrategyName(trip));
        assertEquals(57.5, trip.getTotalPrice());
    }

    // test the builder
    @Test
    void createStandardHoliday_beach_buildsValenciaTrip_Test(){
      Trip trip = travelController.createStandardHoliday("Beach");
      createdTrips.add(trip);
      assertEquals("Valencia", trip.getDestination());
      assertEquals(2, trip.getItems().size());
      assertEquals(760.0, trip.getTotalPrice());
    }

    @Test
    void createStandardHoliday_unknownName_throwsException_Test(){
        int before = travelController.getTrips().size();
        assertThrows(IllegalArgumentException.class, () ->
                travelController.createStandardHoliday("CityTrip"));
        assertEquals(before, travelController.getTrips().size());// no trip was added!
    }




    // SCENARIO 3: deleting a traveller from the system --> must be removed from every trip!

    @Test
    void scenario3_travellerVerwijderenUitSysteemVerwijdertHemUitAlleTrips() {
        // two trips with the same traveller
        Trip trip1 = makeTrip(LocalDate.of(2027, 5, 1), LocalDate.of(2027, 5, 7));
        Trip trip2 = makeTrip(LocalDate.of(2027, 6, 1), LocalDate.of(2027, 6, 7));
        Traveller anna = makeTraveller("Anna", "P-333");
        travelController.assignTraveller(trip1, anna);
        travelController.assignTraveller(trip2, anna);
        assertTrue(trip1.getTravellers().contains(anna));
        assertTrue(trip2.getTravellers().contains(anna));


        // delete Anna from the system and check
        travelController.deleteTraveller(anna);
        createdTravellers.remove(anna); // already deleted -> do not clean up again in tearDown()

        assertFalse(trip1.getTravellers().contains(anna));
        assertFalse(trip2.getTravellers().contains(anna));
        assertFalse(travelController.getTravellers().contains(anna)); // the general list of travellers
    }







    // SCENARIO 4: invalid input must be rejected

    @Test
    void scenario4a_itemBuitenDeReisdatumWordtGeweigerd() {
        Trip trip = makeTrip(LocalDate.of(2027, 5, 1), LocalDate.of(2027, 5, 7));
        LocalDateTime datumBuitenDeReis = LocalDateTime.of(2027, 5, 10, 10, 0); // after endDate

        assertThrows(IllegalArgumentException.class, () ->
                travelController.addItem(trip, "Uitstap", datumBuitenDeReis,
                        ItemType.ACTIVITY, "Lissabon", "te laat gepland", 20.0));


        assertTrue(trip.getItems().isEmpty());
    }

    @Test
    void scenario4b_extraDieNietPastBijHetItemTypeWordtGeweigerd() {
        Trip trip = makeTrip(LocalDate.of(2027, 5, 1), LocalDate.of(2027, 5, 7));
        travelController.addItem(trip, "Museumbezoek", LocalDateTime.of(2027, 5, 2, 10, 0),
                ItemType.ACTIVITY, "Lissabon", "rondleiding", 15.0);
        ItineraryItem museumbezoek = trip.getItems().get(0);

        assertThrows(IllegalArgumentException.class, () ->
                travelController.addExtra(trip, museumbezoek, "breakfast"));

        // Extra check: the price and the extras of the item must not have changed.
        ItineraryItem ongewijzigdItem = trip.getItems().get(0);
        assertTrue(ongewijzigdItem.getExtras().isEmpty());
        assertEquals(15.0, trip.getTotalPrice());
    }






    // =====================================================================================
    // BONUS: extra edge cases on top of the 4 required scenarios
    // =====================================================================================

    @Test
    void bonus_tripAanmakenMetLegeTitelWordtGeweigerd() {
        // validateTrip() in the controller must reject an empty/blank title before a Trip object
        // is ever created or ends up in the repository.
        assertThrows(IllegalArgumentException.class, () ->
                travelController.createTrip("   ", "Lissabon",
                        LocalDate.of(2027, 5, 1), LocalDate.of(2027, 5, 7), "desc"));
    }

    @Test
    void bonus_eindDatumVoorStartDatumWordtGeweigerd() {
        assertThrows(IllegalArgumentException.class, () ->
                travelController.createTrip("Ongeldige reis", "Lissabon",
                        LocalDate.of(2027, 5, 7), LocalDate.of(2027, 5, 1), "desc"));
    }

    @Test
    void bonus_nietGeregistreerdeTravellerToewijzenWordtGeweigerd() {
        // assignTraveller() explicitly checks that the traveller was registered through
        // createTraveller() (and therefore in the repository). A standalone Traveller object
        // that was never created through the controller must not be assignable.
        Trip trip = makeTrip(LocalDate.of(2027, 5, 1), LocalDate.of(2027, 5, 7));
        Traveller nietGeregistreerd = new Traveller("Spook", "spook@mail.com", 25, "BE", "P-999");

        assertThrows(IllegalArgumentException.class, () ->
                travelController.assignTraveller(trip, nietGeregistreerd));
    }

    @Test
    void bonus_ontbijtVerwijderenDatErNietOpzitWordtGeweigerd() {
        // removeExtra() must refuse when the item does not have the given extra at all,
        // instead of simply doing nothing (which would confuse the user).
        Trip trip = makeTrip(LocalDate.of(2027, 5, 1), LocalDate.of(2027, 5, 7));
        travelController.addItem(trip, "Hotel", LocalDateTime.of(2027, 5, 1, 15, 0),
                ItemType.ACCOMMODATION, "Lissabon", "overnachting", 100.0);
        ItineraryItem hotelZonderExtras = trip.getItems().get(0);

        assertThrows(IllegalArgumentException.class, () ->
                travelController.removeExtra(trip, hotelZonderExtras, "breakfast"));
    }
}
