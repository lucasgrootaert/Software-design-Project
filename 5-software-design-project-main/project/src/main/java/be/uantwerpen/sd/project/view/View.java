package be.uantwerpen.sd.project.view;

import be.uantwerpen.sd.project.controller.TravelController;
import be.uantwerpen.sd.project.model.ItemType;
import be.uantwerpen.sd.project.model.Traveller;
import be.uantwerpen.sd.project.model.Trip;
import be.uantwerpen.sd.project.model.itinerary.ItineraryItem;
import be.uantwerpen.sd.project.model.repository.TravelEventType;
import be.uantwerpen.sd.project.model.repository.TripRepository;

import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.time.DateTimeException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

// UI logic of the application. It passes user actions on to the controller and
// observes the TripRepository, so the screen is refreshed after every change.
// It draws nothing itself: all output goes through the RenderPort.
public final class View implements PropertyChangeListener {

    private final TravelController controller;
    private final RenderPort ui;
    private Trip currentTrip;
    private LocalDate currentDate;

    // Registers this View as listener of the repository and fills the screen.
    public View(TravelController controller,TripRepository repository, RenderPort renderPort) {
        this.controller = controller;
        this.ui = renderPort;
        repository.addPropertyChangeListener(this);
        refreshAll();
    }

    // Refreshes the whole screen and offers the standard holidays.
    private void refreshAll() {
        refreshTrips();
        refreshTravellers();
        refreshTripDetails();
        ui.setActionsEnabled(currentTrip != null);
        ui.showStandardHoliday(List.of("Beach","Luxury","Survival"));
    }

    // Shows the current list of trips.
    private void refreshTrips() {
        ui.showTrips(controller.getTrips());
    }

    // Shows the current list of all travellers.
    private void refreshTravellers() {
        ui.showTravellers(controller.getTravellers());
    }

    // Shows the details of the selected trip, or empty values when no trip is selected.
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

    // Shows the items of the selected day, or an empty overview if nothing is selected.
    private void refreshDayOverview(){
        if (currentTrip != null && currentDate != null){
            ui.showDayOverview(currentDate, currentTrip.getItemsForDay(currentDate));
        } else {
            ui.showDayOverview(LocalDate.now(),List.of());
        }
    }

    // Remembers the selected trip and shows its details.
    public void onTripSelected(Trip trip) {
        currentTrip = trip;
        refreshTripDetails();
        ui.setActionsEnabled(trip != null);
    }

    // Creates a new trip; invalid input is shown as an error.
    public void onAddTrip(String title, String destination, LocalDate start, LocalDate end, String description){
        try{
            controller.createTrip(title, destination, start, end, description);
            ui.clearInputs();
        } catch (IllegalArgumentException e){
            ui.showError(e.getMessage());
        }
    }

    // Deletes the given trip.
    public void onDeleteTrip(Trip trip){
        if (trip != null){
            controller.deleteTrip(trip);
        }
    }

    // Updates the given trip; invalid input is shown as an error.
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

    // Remembers the selected day and shows its items.
    public void onDaySelected(LocalDate date){
        currentDate = date;
        if (currentTrip != null && date != null){
            ui.showDayOverview(date, currentTrip.getItemsForDay(date));
        }
    }

    // Creates a predefined holiday package.
    public void onCreateStandardHoliday(String name){
        if (name == null){
            return;
        }
        // The View only knows the name of the package (e.g. "Beach"); the controller decides
        // which concrete TripBuilder belongs to it. This way the View does not need to know
        // the builder classes of the model (no View -> Model coupling).
        try{
            controller.createStandardHoliday(name);
        } catch (IllegalArgumentException e){
            ui.showError(e.getMessage());
        }
    }

    // Parses the age and creates a new traveller.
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

    // Parses the age and updates the given traveller.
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

    // Deletes the traveller from the system and from all trips.
    public void onDeleteTraveller(Traveller traveller){
        if (traveller != null){
            controller.deleteTraveller(traveller);
        }
    }

    // Adds the traveller to the selected trip.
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

    // Removes the traveller from the selected trip only.
    public void onRemoveTravellerFromTrip(Traveller traveller){
        if (traveller == null || currentTrip == null){
            return;
        }
        controller.removeTraveller(currentTrip, traveller);
    }

    // Parses time and price and adds an item to the selected trip.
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

    // Parses time and price and updates the given item.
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

    // Removes the item from the selected trip.
    public void onRemoveItem(ItineraryItem item){
        if (currentTrip != null && item != null){
            controller.removeItem(currentTrip, item);
        }
    }

    // Adds an extra (e.g. breakfast) to the item.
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

    // Shows the available and current extras of the selected item.
    public void onItemSelected(ItineraryItem item){
        ui.showAvailableExtras(controller.getAvailableExtras(item));
        ui.showItemExtras(item == null ? List.of() : item.getExtras());
    }


    // Removes an extra from the item.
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

    // Changes how the price of the selected trip is calculated.
    public void onChangePricingStrategy(String name){
        if (currentTrip == null || name == null){
            return;
        }
        // Same principle: the View only passes the name of the strategy; the controller
        // chooses/creates the concrete PricingStrategy (SumStrategy/PerPersonStrategy).
        try {
            controller.changePricingStrategy(currentTrip,name);
        } catch (IllegalArgumentException e){
            ui.showError(e.getMessage());
        }
    }

    // Called by the repository: refreshes only the parts affected by the type of event.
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
