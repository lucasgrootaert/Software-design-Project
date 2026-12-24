package be.uantwerpen.sd.project.view;

import be.uantwerpen.sd.project.model.Traveller;
import be.uantwerpen.sd.project.model.Trip;
import be.uantwerpen.sd.project.model.itinerary.ItineraryItem;

import java.time.LocalDate;
import java.util.List;

// Contract between the View (UI logic) and the concrete user interface.
// The View only depends on this interface, so it does not need to know JavaFX.
public interface RenderPort {

    // Methods that display data.
    void showTrips(List<Trip> trips);
    void showTravellers(List<Traveller> travellers);
    void showTripTravellers(List<Traveller> travellers);
    void showItems(List<ItineraryItem> items);
    void showAvailableExtras(List<String> extras);
    void showItemExtras(List<String> extras);
    void showDayOverview(LocalDate date,List<ItineraryItem> items);
    void showTotalPrice(double price);
    void showPricingStrategy(String name);
    void showStandardHoliday(List<String> names);

    // Methods that reset the input fields.
    void clearInputs();
    void clearTravellerInputs();
    void clearItemInputs();

    // Enables or disables actions that require a selected trip.
    void setActionsEnabled(boolean hasSelection);

    // Shows an error message to the user.
    void showError(String message);
}
