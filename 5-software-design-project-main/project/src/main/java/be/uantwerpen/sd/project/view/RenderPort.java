package be.uantwerpen.sd.project.view;

import be.uantwerpen.sd.project.model.Traveller;
import be.uantwerpen.sd.project.model.Trip;
import be.uantwerpen.sd.project.model.itinerary.ItineraryItem;

import java.time.LocalDate;
import java.util.List;

public interface RenderPort {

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


    void clearInputs();
    void clearTravellerInputs();
    void clearItemInputs();

    void setActionsEnabled(boolean hasSelection);
    void showError(String message);
}
