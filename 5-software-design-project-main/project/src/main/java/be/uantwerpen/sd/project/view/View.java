package be.uantwerpen.sd.project.view;

import be.uantwerpen.sd.project.controller.TravelController;
import be.uantwerpen.sd.project.model.ItemType;
import be.uantwerpen.sd.project.model.Traveller;
import be.uantwerpen.sd.project.model.Trip;
import be.uantwerpen.sd.project.model.builder.BeachVacationBuilder;
import be.uantwerpen.sd.project.model.builder.LuxuryVacationBuilder;
import be.uantwerpen.sd.project.model.builder.SurvivalVacationBuilder;
import be.uantwerpen.sd.project.model.builder.TripBuilder;
import be.uantwerpen.sd.project.model.itinerary.ItineraryItem;
import be.uantwerpen.sd.project.model.pricing.PerPersonStrategy;
import be.uantwerpen.sd.project.model.pricing.PricingStrategy;
import be.uantwerpen.sd.project.model.pricing.SumStrategy;
import be.uantwerpen.sd.project.model.repository.TravelEventType;
import be.uantwerpen.sd.project.model.repository.TripRepository;

import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.time.DateTimeException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

public final class View implements PropertyChangeListener {

    private final TravelController controller;
    private final RenderPort ui;
    private Trip currentTrip;
    private LocalDate currentDate;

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
            ui.showPricingStrategy(controller.getPricingStrategyName(currentTrip));
        } else {
            ui.showTripTravellers(List.of());
            ui.showItems(List.of());
            ui.showTotalPrice(0);
            ui.showPricingStrategy("Total");
        }
        refreshDayOverview();
    }

    private void refreshDayOverview(){
        if (currentTrip != null && currentDate != null){
            ui.showDayOverview(currentDate, currentTrip.getItemsForDay(currentDate));
        } else {
            ui.showDayOverview(LocalDate.now(),List.of());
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
        currentDate = date;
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

    public void onAddTraveller(String name, String contactInfo,String age, String nationality, String passportNumber){
        try{
            int ageNumber = Integer.parseInt(age.trim());
            controller.createTraveller(name,contactInfo,ageNumber,nationality,passportNumber);
            ui.clearTravellerInputs();
        } catch (NumberFormatException e){
            ui.showError("Age must be a number");
        } catch (IllegalArgumentException e){
            ui.showError(e.getMessage());
        }
    }

    public void onEditTraveller(Traveller traveller, String name, String contactInfo, String age, String nationality, String passportNumber){
        if (traveller == null){
            return;
        }
        try{
            int ageNumber = Integer.parseInt(age.trim());
            controller.editTraveller(traveller,name,contactInfo,ageNumber,nationality,passportNumber);
        } catch (NumberFormatException e){
            ui.showError("Age must be a number");
        } catch (IllegalArgumentException e){
            ui.showError(e.getMessage());
        }
    }

    public void onDeleteTraveller(Traveller traveller){
        if (traveller != null){
            controller.deleteTraveller(traveller);
        }
    }

    public void onAssignTraveller(Traveller traveller){
        if (traveller == null || currentTrip == null){
            return;
        }
        try{
            controller.assignTraveller(currentTrip, traveller);
        } catch (IllegalArgumentException e){
            ui.showError(e.getMessage());
        }
    }

    public void onRemoveTravellerFromTrip(Traveller traveller){
        if (traveller == null || currentTrip == null){
            return;
        }
        controller.removeTraveller(currentTrip, traveller);
    }

    public void onAddItem(String title, LocalDate date, String time, ItemType type, String location, String description,String price){
        if (currentTrip == null){
            return;
        }
        if (date == null || type == null){
            ui.showError("Date and type cannot be null");
            return;
        }
        try{
            LocalTime localTime = LocalTime.parse(time.trim());
            LocalDateTime dateTime = LocalDateTime.of(date,localTime);
            double priceNumber = Double.parseDouble(price.trim());
            controller.addItem(currentTrip,title,dateTime,type,location,description,priceNumber);
            ui.clearItemInputs();
        } catch (DateTimeException e){
            ui.showError("Time must look like 14:30");
        } catch (NumberFormatException e){
            ui.showError("Price must be a number");
        } catch (IllegalArgumentException e){
            ui.showError(e.getMessage());
        }
    }

    public void onEditItem(ItineraryItem item, String title, LocalDate date, String time, ItemType type, String location, String description,String price){
        if (currentTrip == null || item == null){
            return;
        }
        if (date == null || type == null){
            ui.showError("Date and type cannot be null");
            return;
        }
        try{
            LocalTime localTime = LocalTime.parse(time.trim());
            LocalDateTime dateTime = LocalDateTime.of(date,localTime);
            double priceNumber = Double.parseDouble(price.trim());
            controller.editItem(currentTrip,item, title,dateTime,type,location,description,priceNumber);
        } catch (DateTimeException e){
            ui.showError("Time must look like 14:30");
        } catch (NumberFormatException e){
            ui.showError("Price must be a number");
        } catch (IllegalArgumentException e){
            ui.showError(e.getMessage());
        }
    }

    public void onRemoveItem(ItineraryItem item){
        if (currentTrip != null && item != null){
            controller.removeItem(currentTrip, item);
        }
    }

    public void onAddExtra(ItineraryItem item, String extra){
        if (currentTrip == null || item == null || extra == null){
            return;
        }
        try{
            controller.addExtra(currentTrip, item, extra);
        } catch (IllegalArgumentException e){
            ui.showError(e.getMessage());
        }
    }

    public void onItemSelected(ItineraryItem item){
        ui.showAvailableExtras(controller.getAvailableExtras(item));
        ui.showItemExtras(item == null ? List.of() : item.getExtras());
    }


    public void onRemoveExtra(ItineraryItem item, String extra){
        if (currentTrip == null || item == null || extra == null){
            return;
        }
        try{
            controller.removeExtra(currentTrip, item, extra);
        } catch (IllegalArgumentException e){
            ui.showError(e.getMessage());
        }
    }

    public void onChangePricingStrategy(String name){
        if (currentTrip == null || name == null){
            return;
        }
        PricingStrategy strategy;
        switch (name){
            case "Total" -> strategy = new SumStrategy();
            case "Per person" -> strategy = new PerPersonStrategy();
            default -> {
                return;
            }
        }
        try {
            controller.changePricingStrategy(currentTrip,strategy);
        } catch (IllegalArgumentException e){
            ui.showError(e.getMessage());
        }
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
