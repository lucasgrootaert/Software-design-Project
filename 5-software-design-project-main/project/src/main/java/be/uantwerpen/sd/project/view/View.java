package be.uantwerpen.sd.project.view;

import be.uantwerpen.sd.project.controller.TravelController;
import be.uantwerpen.sd.project.model.Trip;
import be.uantwerpen.sd.project.model.builder.BeachVacationBuilder;
import be.uantwerpen.sd.project.model.builder.LuxuryVacationBuilder;
import be.uantwerpen.sd.project.model.builder.SurvivalVacationBuilder;
import be.uantwerpen.sd.project.model.builder.TripBuilder;
import be.uantwerpen.sd.project.model.repository.TravelEventType;
import be.uantwerpen.sd.project.model.repository.TripRepository;

import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.time.LocalDate;
import java.util.List;

public final class View implements PropertyChangeListener {

    private final TravelController controller;
    private final RenderPort ui;
    private Trip currentTrip;

    public View(TravelController controller,TripRepository repository, RenderPort renderPort) {
        this.controller = controller;
        this.ui = renderPort;
        repository.addPropertyChangeListener(this);
        refreshAll();
    }

    private void refreshAll() {
        refreshTrips();
        refreshTravellers();
        refreshTripDetails();
        ui.setActionsEnabled(currentTrip != null);
        ui.showStandardHoliday(List.of("Beach","Luxury","Survival"));
    }

    private void refreshTrips() {
        ui.showTrips(controller.getTrips());
    }

    private void refreshTravellers() {
        ui.showTravellers(controller.getTravellers());
    }

    private void refreshTripDetails() {
        if (currentTrip != null) {
            ui.showTripTravellers(currentTrip.getTravellers());
            ui.showItems(currentTrip.getItems());
            ui.showTotalPrice(currentTrip.getTotalPrice());
        } else {
            ui.showTripTravellers(List.of());
            ui.showItems(List.of());
            ui.showTotalPrice(0);
        }
    }

    public void onTripSelected(Trip trip) {
        currentTrip = trip;
        refreshTripDetails();
        ui.setActionsEnabled(trip != null);
    }

    public void onAddTrip(String title, String destination, LocalDate start, LocalDate end, String description){
        try{
            controller.createTrip(title, destination, start, end, description);
            ui.clearInputs();
        } catch (IllegalArgumentException e){
            ui.showError(e.getMessage());
        }
    }

    public void onDeleteTrip(Trip trip){
        if (trip != null){
            controller.deleteTrip(trip);
        }
    }

    public void onEditTrip(Trip trip, String title, String destination, LocalDate start, LocalDate end, String description){
        if (trip == null){
            return;
        }
        try{
            controller.editTrip(trip, title, destination, start, end, description);
        } catch (IllegalArgumentException e){
            ui.showError(e.getMessage());
        }
    }

    public void onDaySelected(LocalDate date){
        if (currentTrip != null && date != null){
            ui.showDayOverview(date, currentTrip.getItemsForDay(date));
        }
    }

    public void onCreateStandardHoliday(String name){
        if (name == null){
            return;
        }
        TripBuilder builder;
        switch (name){
            case "Beach" -> builder = new BeachVacationBuilder();
            case "Luxury" -> builder = new LuxuryVacationBuilder();
            case "Survival" -> builder = new SurvivalVacationBuilder();
            default -> {
                return;
            }
        }
        controller.createStandardHoliday(builder);
    }

    @Override
    public void propertyChange(PropertyChangeEvent evt) {
        if (!(evt.getNewValue() instanceof TravelEventType type)) {return;}
        switch (type){
            case TRIP_ADDED, TRIP_UPDATED ->{
                refreshTrips();
                refreshTripDetails();
            }
            case TRIP_REMOVED -> {
                if (currentTrip != null && !controller.getTrips().contains(currentTrip)){
                    currentTrip = null;
                    ui.setActionsEnabled(false);
                }
                refreshTrips();
                refreshTripDetails();
            }
            case TRAVELLER_ADDED, TRAVELLER_UPDATED,TRAVELLER_REMOVED -> {
                refreshTravellers();
                refreshTripDetails();
            }
            case ITEM_CHANGED -> {
                refreshTripDetails();
            }
        }
    }
}
