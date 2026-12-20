package be.uantwerpen.sd.project.controller;

import be.uantwerpen.sd.project.model.ItemType;
import be.uantwerpen.sd.project.model.Traveller;
import be.uantwerpen.sd.project.model.Trip;
import be.uantwerpen.sd.project.model.builder.HolidayDirector;
import be.uantwerpen.sd.project.model.builder.TripBuilder;
import be.uantwerpen.sd.project.model.itinerary.BasicItem;
import be.uantwerpen.sd.project.model.itinerary.BreakfastExtra;
import be.uantwerpen.sd.project.model.itinerary.InsuranceExtra;
import be.uantwerpen.sd.project.model.itinerary.ItineraryItem;
import be.uantwerpen.sd.project.model.observer.PriceCalculator;
import be.uantwerpen.sd.project.model.pricing.PricingStrategy;
import be.uantwerpen.sd.project.model.pricing.SumStrategy;
import be.uantwerpen.sd.project.model.repository.TripRepository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

public class TravelController {

    private TripRepository repository;
    private HolidayDirector director;
    private final Map<Trip,PriceCalculator> calculators = new HashMap<>();

    public TravelController() {
        this.repository = TripRepository.getInstance();
        this.director = new HolidayDirector();
    }

    // ---------- Trips ----------


    // de gebruiker zal zelf alles in bij deze methode (via een formulier)
    public Trip createTrip(String title, String destination, LocalDate startDate, LocalDate endDate, String description) {
        Trip trip = new Trip();
        trip.setTitle(title);
        trip.setDestination(destination);
        trip.setStartDate(startDate);
        trip.setEndDate(endDate);
        trip.setDescription(description);
        registerTrip(trip,new SumStrategy());
        return trip;
    }

    private void registerTrip(Trip trip, PricingStrategy pricingStrategy) {// hulpfunctie
        PriceCalculator calculator = new PriceCalculator(pricingStrategy);
        calculators.put(trip, calculator);
        trip.addObserver(calculator);
        repository.addTrip(trip);
    }

    // hier kiest de gebruiker gwn een kant en klaar pakket
    public Trip createStandardHoliday(TripBuilder builder) {
        Trip trip = director.construct(builder);
        registerTrip(trip,new SumStrategy());
        return trip;
    }

    public void changePricingStrategy(Trip trip,PricingStrategy pricingStrategy) {
        PriceCalculator currentCalculator = calculators.get(trip);
        currentCalculator.setStrategy(pricingStrategy);
        currentCalculator.update(trip);
    }

    public void editTrip(Trip trip, String title, String destination, LocalDate startDate, LocalDate endDate, String description) {
        trip.setTitle(title);
        trip.setDestination(destination);
        trip.setStartDate(startDate);
        trip.setEndDate(endDate);
        trip.setDescription(description);
    }

    public void deleteTrip(Trip trip) {
        calculators.remove(trip);
        repository.removeTrip(trip);
    }

    // ---------- Travellers ----------

    public Traveller createTraveller(String name, String contactInfo, int age, String nationality, String passportNumber) {
        Traveller traveller = new Traveller(name,contactInfo,age,nationality,passportNumber);
        repository.addTraveller(traveller);
        return traveller;
    }

    public void editTraveller(Traveller traveller, String name, String contactInfo, int age, String nationality, String passportNumber) {
        traveller.setName(name);
        traveller.setContactInfo(contactInfo);
        traveller.setAge(age);
        traveller.setNationality(nationality);
        traveller.setPassportNumber(passportNumber);
    }

    public void deleteTraveller(Traveller traveller) { // traveller uit ons systeem verwijderen
        for(Trip trip:repository.getTrips()) {
            trip.removeTraveller(traveller); // uit alle trips halen
        }
        repository.removeTraveller(traveller);// uit onze repository

    }

    public void assignTraveller(Trip trip, Traveller traveller) {
        if(trip.getTravellers().contains(traveller)) {
            return;
        }
        trip.addTraveller(traveller);
    }

    public void removeTraveller(Trip trip, Traveller traveller) { // traveller uit 1 reis halen
       trip.removeTraveller(traveller);
    }

    // ---------- Itinerary ----------

    public void addItem(Trip trip, String title, LocalDateTime dateTime, ItemType type, String location, String description, double price) {
        if (dateTime.toLocalDate().isBefore(trip.getStartDate()) || dateTime.toLocalDate().isAfter(trip.getEndDate())) {
          throw new IllegalArgumentException();//controle datum
      }
          BasicItem item = new BasicItem(title, dateTime, type, location, description, price);
          trip.addItem(item);
    }

    public void addExtra(Trip trip, ItineraryItem item, String extra) {
        ItineraryItem decorated;
        if (extra.equalsIgnoreCase("breakfast")) {
            decorated = new BreakfastExtra(item);
        } else if (extra.equalsIgnoreCase("insurance")) {
            decorated = new InsuranceExtra(item);
        } else {
            throw new IllegalArgumentException("Onbekende extra: " + extra);
        }
        trip.removeItem(item);
        trip.addItem(decorated);

    }

    public void removeItem(Trip trip, ItineraryItem item) {
        trip.removeItem(item);
    }
}
