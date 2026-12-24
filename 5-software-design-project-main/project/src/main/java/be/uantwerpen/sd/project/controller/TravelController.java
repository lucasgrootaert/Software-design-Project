package be.uantwerpen.sd.project.controller;

import be.uantwerpen.sd.project.model.ItemType;
import be.uantwerpen.sd.project.model.Traveller;
import be.uantwerpen.sd.project.model.Trip;
import be.uantwerpen.sd.project.model.builder.BeachVacationBuilder;
import be.uantwerpen.sd.project.model.builder.HolidayDirector;
import be.uantwerpen.sd.project.model.builder.LuxuryVacationBuilder;
import be.uantwerpen.sd.project.model.builder.SurvivalVacationBuilder;
import be.uantwerpen.sd.project.model.builder.TripBuilder;
import be.uantwerpen.sd.project.model.itinerary.BasicItem;
import be.uantwerpen.sd.project.model.itinerary.BreakfastExtra;
import be.uantwerpen.sd.project.model.itinerary.InsuranceExtra;
import be.uantwerpen.sd.project.model.itinerary.ItineraryItem;
import be.uantwerpen.sd.project.model.observer.PriceCalculator;
import be.uantwerpen.sd.project.model.pricing.PerPersonStrategy;
import be.uantwerpen.sd.project.model.pricing.PricingStrategy;
import be.uantwerpen.sd.project.model.pricing.SumStrategy;
import be.uantwerpen.sd.project.model.repository.TravelEventType;
import be.uantwerpen.sd.project.model.repository.TripRepository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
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
        validateTrip(title, startDate, endDate);
        Trip trip = new Trip();
        trip.setTitle(title);
        trip.setDestination(destination);
        trip.setStartDate(startDate);
        trip.setEndDate(endDate);
        trip.setDescription(description);
        registerTrip(trip,new SumStrategy());
        return trip;
    }

    public List<Trip> getTrips() {
        return repository.getTrips();
    }

    public void editTrip(Trip trip, String title, String destination, LocalDate startDate, LocalDate endDate, String description) {
        validateTrip(title, startDate, endDate);
        for (ItineraryItem item : trip.getItems()){
            LocalDate date = item.getDateTime().toLocalDate();
            if (date.isBefore(startDate) || date.isAfter(endDate)) {
                throw new IllegalArgumentException("Item '" + item.getTitle() + "' falls outside the new trip dates");
            }
        }
        trip.setTitle(title);
        trip.setDestination(destination);
        trip.setStartDate(startDate);
        trip.setEndDate(endDate);
        trip.setDescription(description);
        repository.fire(TravelEventType.TRIP_UPDATED);
    }

    private void validateTrip(String title, LocalDate startDate, LocalDate endDate){
        if (title == null || title.isBlank()){
            throw new IllegalArgumentException("Invalid trip title");
        }
        if (startDate == null){
            throw new IllegalArgumentException("Invalid trip start date");
        }
        if (endDate == null){
            throw new IllegalArgumentException("Invalid trip end date");
        }
        if (endDate.isBefore(startDate)){
            throw new IllegalArgumentException("End date cannot be before start date");
        }
    }

    public void deleteTrip(Trip trip) {
        calculators.remove(trip);
        repository.removeTrip(trip);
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

    // Overload voor de View: de View mag de concrete TripBuilder-klassen niet kennen
    // (anders zou de view rechtstreeks met het model/de builders praten, wat niet mag
    // volgens MVC). De View geeft enkel de naam van het pakket door; de controller kent
    // de mapping naar de concrete builder.
    public Trip createStandardHoliday(String holidayType) {
        TripBuilder builder = resolveBuilder(holidayType);
        return createStandardHoliday(builder);
    }

    private TripBuilder resolveBuilder(String holidayType) {
        if (holidayType == null) {
            throw new IllegalArgumentException("Invalid holiday type");
        }
        return switch (holidayType) {
            case "Beach" -> new BeachVacationBuilder();
            case "Luxury" -> new LuxuryVacationBuilder();
            case "Survival" -> new SurvivalVacationBuilder();
            default -> throw new IllegalArgumentException("Unknown holiday type: " + holidayType);
        };
    }

    public void changePricingStrategy(Trip trip,PricingStrategy pricingStrategy) {
        if (calculators.get(trip) == null){
            throw new IllegalArgumentException("Trip is not registered");
        }
        PriceCalculator currentCalculator = calculators.get(trip);
        currentCalculator.setStrategy(pricingStrategy);
        currentCalculator.update(trip);
        repository.fire(TravelEventType.TRIP_UPDATED);
    }

    // Zelfde reden als hierboven: de View mag SumStrategy/PerPersonStrategy niet
    // rechtstreeks aanmaken. Ze geeft enkel de naam van de strategie door.
    public void changePricingStrategy(Trip trip, String strategyName) {
        changePricingStrategy(trip, resolveStrategy(strategyName));
    }

    private PricingStrategy resolveStrategy(String strategyName) {
        if (strategyName == null) {
            throw new IllegalArgumentException("Invalid pricing strategy");
        }
        return switch (strategyName) {
            case "Total" -> new SumStrategy();
            case "Per person" -> new PerPersonStrategy();
            default -> throw new IllegalArgumentException("Unknown pricing strategy: " + strategyName);
        };
    }

    // ---------- Travellers ----------

    public Traveller createTraveller(String name, String contactInfo, int age, String nationality, String passportNumber) {
        validateTraveller(name, age, nationality, passportNumber);
        Traveller traveller = new Traveller(name,contactInfo,age,nationality,passportNumber);
        repository.addTraveller(traveller);
        return traveller;
    }

    public List<Traveller> getTravellers() {
        return repository.getTravellers();
    }

    public void editTraveller(Traveller traveller, String name, String contactInfo, int age, String nationality, String passportNumber) {
        validateTraveller(name, age, nationality, passportNumber);
        traveller.setName(name);
        traveller.setContactInfo(contactInfo);
        traveller.setAge(age);
        traveller.setNationality(nationality);
        traveller.setPassportNumber(passportNumber);
        repository.fire(TravelEventType.TRAVELLER_UPDATED);
    }

    private void validateTraveller(String name, int age, String nationality, String passportNumber){
        if (name == null || name.isBlank()){
            throw new IllegalArgumentException("Invalid traveller's name");
        }
        if (age < 0){
            throw new IllegalArgumentException("Invalid traveller's age");
        }
        if (nationality == null || nationality.isBlank()){
            throw new IllegalArgumentException("Invalid traveller's nationality");
        }
        if (passportNumber == null || passportNumber.isBlank()){
            throw new IllegalArgumentException("Invalid traveller's passportNumber");
        }
    }

    public void deleteTraveller(Traveller traveller) { // traveller uit ons systeem verwijderen
        for(Trip trip:repository.getTrips()) {
            trip.removeTraveller(traveller); // uit alle trips halen
        }
        repository.removeTraveller(traveller);// uit onze repository
    }

    public void assignTraveller(Trip trip, Traveller traveller) {
        if (!repository.getTravellers().contains(traveller)){
            throw new IllegalArgumentException("Traveller is not registered");
        }
        if(trip.getTravellers().contains(traveller)) {
            return;
        }
        trip.addTraveller(traveller);
        repository.fire(TravelEventType.TRIP_UPDATED);
    }

    public void removeTraveller(Trip trip, Traveller traveller) { // traveller uit 1 reis halen
       trip.removeTraveller(traveller);
       repository.fire(TravelEventType.TRIP_UPDATED);
    }

    // ---------- Itinerary ----------

    public void addItem(Trip trip, String title, LocalDateTime dateTime, ItemType type, String location, String description, double price) {
        validateItem(trip, title, dateTime, type, location, description, price);
        BasicItem item = new BasicItem(title, dateTime, type, location, description, price);
        trip.addItem(item);
        repository.fire(TravelEventType.ITEM_CHANGED);
    }

    public void addExtra(Trip trip, ItineraryItem item, String extra) {
        if (!trip.getItems().contains(item)) {
            throw new IllegalArgumentException("Item does not belong to this trip");
        }
        if (!getAvailableExtras(item).contains(extra.toLowerCase())){
            throw new IllegalArgumentException("This extra is not available for this item");
        }
        ItineraryItem decorated = createExtra(item, extra.toLowerCase());
        trip.replaceItem(item, decorated);
        repository.fire(TravelEventType.ITEM_CHANGED);
    }

    public void editItem(Trip trip, ItineraryItem item, String title, LocalDateTime dateTime, ItemType type, String location, String description, double price) {
        if (!trip.getItems().contains(item)){
            throw new IllegalArgumentException("Item does not belong to this trip");
        }
        validateItem(trip, title, dateTime, type, location, description, price);
        ItineraryItem rebuilt = new BasicItem(title, dateTime, type, location, description, price);
        for (String name : item.getExtras()){
            if (getAvailableExtras(rebuilt).contains(name)){
                rebuilt = createExtra(rebuilt, name);
            }
        }
        trip.replaceItem(item, rebuilt);
        repository.fire(TravelEventType.ITEM_CHANGED);
    }

    private void validateItem(Trip trip, String title, LocalDateTime dateTime, ItemType type, String location, String description, double price) {
        if (title == null || title.isBlank()){
            throw new IllegalArgumentException("Invalid item title");
        }
        if (dateTime == null){
            throw new IllegalArgumentException("Invalid item date");
        }
        if (dateTime.toLocalDate().isBefore(trip.getStartDate()) || dateTime.toLocalDate().isAfter(trip.getEndDate())) {
            throw new IllegalArgumentException("Item date must be within the trip dates");//controle datum
        }
        if (type == null){
            throw new IllegalArgumentException("Invalid item type");
        }
        if (price < 0){
            throw new IllegalArgumentException("Invalid item price");
        }
    }

    public void removeItem(Trip trip, ItineraryItem item) {
        trip.removeItem(item);
        repository.fire(TravelEventType.ITEM_CHANGED);
    }

    public List<String> getAvailableExtras(ItineraryItem item) {
        List<String> available = new ArrayList<>();
        if (item == null){
            return available;
        }
        if (item.getType() == ItemType.ACCOMMODATION){
            available.add("breakfast");
        }
        if (item.getType() == ItemType.ACCOMMODATION || item.getType() == ItemType.TRANSPORT){
            available.add("insurance");
        }
        available.removeAll(item.getExtras());
        return available;
    }

    private ItineraryItem createExtra(ItineraryItem item, String extra){
        if (extra.equalsIgnoreCase("breakfast")){
            return new BreakfastExtra(item);
        }
        if (extra.equalsIgnoreCase("insurance")){
            return new InsuranceExtra(item);
        }
        throw new IllegalArgumentException("Unknown extra: " + extra);
    }

    public void removeExtra(Trip trip, ItineraryItem item, String extra){
        if (!trip.getItems().contains(item)){
            throw new IllegalArgumentException("Item does not belong to this trip");
        }
        if (!item.getExtras().contains(extra)){
            throw new IllegalArgumentException("Item does not have this extra");
        }
        ItineraryItem rebuilt = item.getBaseItem();
        for (String name : item.getExtras()){
            if (!name.equals(extra)){
                rebuilt = createExtra(rebuilt, name);
            }
        }
        trip.replaceItem(item, rebuilt);
        repository.fire(TravelEventType.ITEM_CHANGED);
    }

    public String getPricingStrategyName(Trip trip){
        PriceCalculator calculator = calculators.get(trip);
        if (calculator == null){
            return "Total";
        }
        return calculator.getStrategy().getName();
    }
}
