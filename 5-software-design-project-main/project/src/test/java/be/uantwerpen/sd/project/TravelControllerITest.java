package be.uantwerpen.sd.project;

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
 * Integratietest voor TravelController.
 *
 * WAAROM een integratietest (in tegenstelling tot de unittests van Trip)?
 * Een unittest isoleert 1 klasse (Trip) en test die los van de rest. Een integratietest
 * test net de SAMENWERKING tussen meerdere lagen: de controller (TravelController), de
 * modelklassen (Trip, Traveller, ItineraryItem), de repository (TripRepository, een
 * singleton) en de patronen die daartussen spelen (Observer -> PriceCalculator,
 * Strategy -> PricingStrategy, Decorator -> ExtraDecorator/BreakfastExtra/InsuranceExtra).
 * We roepen dus NOOIT rechtstreeks methodes op Trip aan om de prijs te wijzigen; we gaan
 * altijd via de controller, precies zoals de echte UI dat zou doen.
 *
 * BELANGRIJK om te weten bij het nalezen: TripRepository.getInstance() is een SINGLETON.
 * Dat betekent dat alle testmethodes in dit bestand (en zelfs in andere testbestanden)
 * dezelfde onderliggende lijst van trips/travellers delen! Als we na een test niets
 * opruimen, blijven aangemaakte trips/travellers "hangen" en kunnen ze volgende tests
 * doen falen (bv. tellingen die niet meer kloppen, of een traveller die toevallig al
 * aan een andere trip hangt). Daarom houden we in createdTrips/createdTravellers bij
 * wat we zelf aanmaakten, en ruimen we dat netjes op in tearDown() na elke test.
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
    public void tearDown() { // needed because of te singleton
        for (Traveller traveller : createdTravellers) {
            travelController.deleteTraveller(traveller);
        }
        for (Trip trip : createdTrips) {
            travelController.deleteTrip(trip);
        }
        createdTravellers.clear();
        createdTrips.clear();
    }

    // hulpmethodes for testdata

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


    // SCENARIO 1: The Price follows (observer + decorator) __________________________________________________

    @Test
    void scenario1_prijsLooptMeeBijHotelEnOntbijt() {
        // make trip and add a hotel (100eur) --> notifies observer (sumstrategy)
        Trip trip = makeTrip(LocalDate.of(2027, 5, 1), LocalDate.of(2027, 5, 7));
        travelController.addItem(trip, "Hotel", LocalDateTime.of(2027, 5, 1, 15, 0),
                ItemType.ACCOMMODATION, "Lissabon", "overnachting", 100.0);

        assertEquals(100.0, trip.getTotalPrice());

        // adding breakfast
        ItineraryItem hotel = trip.getItems().get(0);
        travelController.addExtra(trip, hotel, "breakfast");
        // valid extra? --> wraps item with breakfastExtra --> replaces olditem with new --> notify observer

        ItineraryItem hotelMetOntbijt = trip.getItems().get(0);
        assertTrue(hotelMetOntbijt.getExtras().contains("breakfast"));
        assertEquals(105.0, trip.getTotalPrice());

        //deleting breakfast --> rebuilds the item without breakfast --> replaces olditem with new --> notify observer
        travelController.removeExtra(trip, hotelMetOntbijt, "breakfast");

        ItineraryItem hotelZonderOntbijt = trip.getItems().get(0);
        assertFalse(hotelZonderOntbijt.getExtras().contains("breakfast"));
        assertEquals(100.0, trip.getTotalPrice());
    }


    // SCENARIO 2: Price strategy changement______________________________________

    @Test
    void scenario2_prijsPerPersoonWordtGehalveerdBijTweeTravellers() {
        // trip with item of 100 eur (default strategy = SumStrategy) --> Totalprice = sum of items (#travellers independent)
        Trip trip = makeTrip(LocalDate.of(2027, 5, 1), LocalDate.of(2027, 5, 7));
        travelController.addItem(trip, "Vlucht", LocalDateTime.of(2027, 5, 1, 8, 0),
                ItemType.TRANSPORT, "Brussel", "vlucht naar Lissabon", 100.0);

        ItineraryItem flight = trip.getItems().get(0);
        travelController.addExtra(trip,flight , "insurance");

        assertEquals(115.0, trip.getTotalPrice());
        assertEquals("Total", travelController.getPricingStrategyName(trip));

        //assigning 2 travellers --> notifies observers --> strategy stays the same
        Traveller anna = makeTraveller("Anna", "P-111");
        Traveller bram = makeTraveller("Bram", "P-222");
        travelController.assignTraveller(trip, anna);
        travelController.assignTraveller(trip, bram);
        assertEquals(2, trip.getTravellers().size());
        assertEquals(115.0, trip.getTotalPrice());


        //changing to perpersonstrategy (strategy pattern)
        travelController.changePricingStrategy(trip, new PerPersonStrategy());// immediatly updates calculator

        assertEquals("Per person", travelController.getPricingStrategyName(trip));
        assertEquals(57.5, trip.getTotalPrice());
    }

    //de builder testen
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
        assertEquals(before, travelController.getTrips().size());// geen trip bijgekomen !
    }




    // SCENARIO 3:deleting traveller from system --> needs to be deleted from every trip!

    @Test
    void scenario3_travellerVerwijderenUitSysteemVerwijdertHemUitAlleTrips() {
        // two trips with same traveller
        Trip trip1 = makeTrip(LocalDate.of(2027, 5, 1), LocalDate.of(2027, 5, 7));
        Trip trip2 = makeTrip(LocalDate.of(2027, 6, 1), LocalDate.of(2027, 6, 7));
        Traveller anna = makeTraveller("Anna", "P-333");
        travelController.assignTraveller(trip1, anna);
        travelController.assignTraveller(trip2, anna);
        assertTrue(trip1.getTravellers().contains(anna));
        assertTrue(trip2.getTravellers().contains(anna));


        // delete anna from system and check
        travelController.deleteTraveller(anna);
        createdTravellers.remove(anna); // al verwijderd -> niet nog eens opruimen in tearDown()

        assertFalse(trip1.getTravellers().contains(anna));
        assertFalse(trip2.getTravellers().contains(anna));
        assertFalse(travelController.getTravellers().contains(anna)); // the general list of travellers
    }







    // SCENARIO 4: fault input needs to be declined

    @Test
    void scenario4a_itemBuitenDeReisdatumWordtGeweigerd() {
        Trip trip = makeTrip(LocalDate.of(2027, 5, 1), LocalDate.of(2027, 5, 7));
        LocalDateTime datumBuitenDeReis = LocalDateTime.of(2027, 5, 10, 10, 0); // na endDate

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

        // Extra controle: de prijs en de extra's van het item mogen niet gewijzigd zijn.
        ItineraryItem ongewijzigdItem = trip.getItems().get(0);
        assertTrue(ongewijzigdItem.getExtras().isEmpty());
        assertEquals(15.0, trip.getTotalPrice());
    }






    // =====================================================================================
    // BONUS: extra randgevallen bovenop de 4 verplichte scenario's
    // =====================================================================================

    @Test
    void bonus_tripAanmakenMetLegeTitelWordtGeweigerd() {
        // validateTrip() in de controller moet een lege/blanco titel al tegenhouden voor er
        // ooit een Trip-object wordt aangemaakt of in de repository terechtkomt.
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
        // assignTraveller() controleert expliciet of de traveller wel degelijk via
        // createTraveller() (en dus via de repository) geregistreerd is. Een "los" Traveller-
        // object dat nooit via de controller werd aangemaakt, mag niet toegewezen kunnen worden.
        Trip trip = makeTrip(LocalDate.of(2027, 5, 1), LocalDate.of(2027, 5, 7));
        Traveller nietGeregistreerd = new Traveller("Spook", "spook@mail.com", 25, "BE", "P-999");

        assertThrows(IllegalArgumentException.class, () ->
                travelController.assignTraveller(trip, nietGeregistreerd));
    }

    @Test
    void bonus_ontbijtVerwijderenDatErNietOpzitWordtGeweigerd() {
        // removeExtra() moet weigeren als het item de opgegeven extra helemaal niet heeft,
        // in plaats van gewoon niets te doen (wat verwarrend zou zijn voor de gebruiker).
        Trip trip = makeTrip(LocalDate.of(2027, 5, 1), LocalDate.of(2027, 5, 7));
        travelController.addItem(trip, "Hotel", LocalDateTime.of(2027, 5, 1, 15, 0),
                ItemType.ACCOMMODATION, "Lissabon", "overnachting", 100.0);
        ItineraryItem hotelZonderExtras = trip.getItems().get(0);

        assertThrows(IllegalArgumentException.class, () ->
                travelController.removeExtra(trip, hotelZonderExtras, "breakfast"));
    }
}
