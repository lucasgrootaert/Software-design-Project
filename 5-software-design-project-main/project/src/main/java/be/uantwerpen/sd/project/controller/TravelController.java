package be.uantwerpen.sd.project.controller;

import be.uantwerpen.sd.project.model.ItemType;
import be.uantwerpen.sd.project.model.Traveller;
import be.uantwerpen.sd.project.model.Trip;
import be.uantwerpen.sd.project.model.builder.HolidayDirector;
import be.uantwerpen.sd.project.model.builder.TripBuilder;
import be.uantwerpen.sd.project.model.itinerary.ItineraryItem;
import be.uantwerpen.sd.project.model.repository.TripRepository;

import java.time.LocalDate;
import java.time.LocalDateTime;

public class TravelController {

    private TripRepository repository;
    private HolidayDirector director;

    public TravelController() {
        this.repository = TripRepository.getInstance();
        this.director = new HolidayDirector();
    }

    // ---------- Trips ---------- ballalalalalallalala

    public Trip createTrip(String title, String destination, LocalDate startDate, LocalDate endDate, String description) {
        // TODO
        return null;
    }

    public Trip createStandardHoliday(TripBuilder builder) {
        // TODO
        return null;
    }

    public void editTrip(Trip trip, String title, String destination, LocalDate startDate, LocalDate endDate, String description) {
        // TODO
    }

    public void deleteTrip(Trip trip) {
        // TODO
    }

    // ---------- Travellers ----------

    public Traveller createTraveller(String name, String contactInfo, int age, String nationality, String passportNumber) {
        // TODO
        return null;
    }

    public void editTraveller(Traveller traveller, String name, String contactInfo, int age, String nationality, String passportNumber) {
        // TODO
    }

    public void deleteTraveller(Traveller traveller) {
        // TODO
    }

    public void assignTraveller(Trip trip, Traveller traveller) {
        // TODO
    }

    public void removeTraveller(Trip trip, Traveller traveller) {
        // TODO
    }

    // ---------- Itinerary ----------

    public void addItem(Trip trip, String title, LocalDateTime dateTime, ItemType type, String location, String description, double price) {
        // TODO
    }

    public void addExtra(Trip trip, ItineraryItem item, String extra) {
        // TODO
    }

    public void removeItem(Trip trip, ItineraryItem item) {
        // TODO
    }
}
