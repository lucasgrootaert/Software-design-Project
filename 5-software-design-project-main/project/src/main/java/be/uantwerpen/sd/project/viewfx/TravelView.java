package be.uantwerpen.sd.project.viewfx;

import be.uantwerpen.sd.project.model.ItemType;
import be.uantwerpen.sd.project.model.Traveller;
import be.uantwerpen.sd.project.model.Trip;
import be.uantwerpen.sd.project.model.itinerary.ItineraryItem;
import be.uantwerpen.sd.project.view.RenderPort;
import be.uantwerpen.sd.project.view.View;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

import java.time.LocalDate;
import java.util.List;

// JavaFX implementation of RenderPort. It builds the screen, forwards user actions
// to the View and displays the data it receives.
public class TravelView extends BorderPane implements RenderPort {
    private View logic;

    // Lists, input fields, buttons and labels of the screen.
    private final ListView<Trip> tripList = new ListView<>();
    private final ListView<Traveller> travellerList = new ListView<>();
    private final ListView<Traveller> tripTravellerList = new ListView<>();
    private final ListView<ItineraryItem> itemList = new ListView<>();
    private final ListView<ItineraryItem> dayList = new ListView<>();


    private final TabPane tabs = new TabPane();
    private final TextField titleField = new TextField();
    private final TextField destinationField = new TextField();
    private final TextField descriptionField = new TextField();

    private final TextField travellerNameField = new TextField();
    private final TextField travellerContactField = new TextField();
    private final TextField travellerAgeField = new TextField();
    private final TextField travellerNationalityField = new TextField();
    private final TextField travellerPassportField = new TextField();

    private final TextField itemTitleField = new TextField();
    private final TextField itemTimeField = new TextField();
    private final TextField itemLocationField = new TextField();
    private final TextField itemPriceField = new TextField();
    private final TextField itemDescriptionField = new TextField();

    private final DatePicker startPicker = new DatePicker();
    private final DatePicker endPicker = new DatePicker();
    private final DatePicker itemDatePicker = new DatePicker();
    private final DatePicker dayPicker = new DatePicker();

    private final Button addTripButton = new Button("Add");
    private final Button deleteTripButton = new Button("Delete");
    private final Button editTripButton = new Button("Edit");

    private final Button createHolidayButton = new Button("Create standard holiday");

    private final Button addTravellerButton = new Button("Add");
    private final Button editTravellerButton = new Button("Edit");
    private final Button deleteTravellerButton = new Button("Delete");
    private final Button assignTravellerButton = new Button("Assign to trip");
    private final Button removeTravellerButton = new Button("Remove from trip");

    private final Button addItemButton = new Button("Add");
    private final Button editItemButton = new Button("Edit");
    private final Button deleteItemButton = new Button("Delete");
    private final Button addExtraButton = new Button("Add extra");
    private final Button removeExtraButton = new Button("Remove extra");

    private final Button prevDayButton = new Button("◀");
    private final Button nextDayButton = new Button("▶");

    private final Button newTripButton = new Button("New");
    private final Button newTravellerButton = new Button("New");
    private final Button newItemButton = new Button("New");

    private final ComboBox<String> holidayBox = new ComboBox<>();
    private final ComboBox<ItemType> itemTypeBox = new ComboBox<>();
    private final ComboBox<String> itemExtrasBox = new ComboBox<>();
    private final ComboBox<String> extraBox = new ComboBox<>();
    private final ComboBox<String> strategyBox = new ComboBox<>();

    private final Label dayTotalLabel = new Label("Total: €0.0");
    private final Label totalPriceLabel = new Label("Price: €0.0");

    // Prevents that updating the strategy box from code counts as a user choice.
    private boolean updatingStrategy = false;


    // Builds the layout and connects the event handlers.
    public TravelView() {
        setPadding(new Insets(12));
        Label title = new Label("Trips");
        VBox left = new VBox(8,title,tripList);
        left.setPadding(new Insets(8));
        setLeft(left);

        // ---- Trip list (left side) ----
        // Each trip is shown as: title - destination (start date - end date).
        tripList.setCellFactory(param -> new ListCell<Trip>() {
            @Override
            protected void updateItem(Trip t, boolean empty) {
                super.updateItem(t, empty);
                if (empty || t == null) {
                    setText(null);
                    return;
                }
                setText(t.getTitle() + " - " + t.getDestination() + " (" + t.getStartDate() + " tot " + t.getEndDate() + ")");
            }
        });

        // Selecting a trip notifies the View, fills the trip form and moves the day overview
        // to a date within the trip. Without a selection the form is cleared.
        tripList.getSelectionModel().selectedItemProperty().addListener((observable, oldValue, newValue) -> {
            if (logic != null) {
                logic.onTripSelected(newValue);
            }
            if (newValue != null) {
                titleField.setText(newValue.getTitle());
                destinationField.setText(newValue.getDestination());
                descriptionField.setText(newValue.getDescription());
                startPicker.setValue(newValue.getStartDate());
                endPicker.setValue(newValue.getEndDate());
                if (dayPicker.getValue() == null || dayPicker.getValue().isBefore(newValue.getStartDate()) || dayPicker.getValue().isAfter(newValue.getEndDate())) {
                    dayPicker.setValue(newValue.getStartDate());
                }
            } else {
                clearInputs();
            }
        });

        // ---- Travellers tab ----
        // Both lists show a traveller as name (nationality). Selecting a traveller in the list
        // of all travellers fills the form; without a selection the form is cleared.
        travellerList.setCellFactory(param -> new ListCell<Traveller>(){
            @Override
            protected void updateItem(Traveller t, boolean empty) {
                super.updateItem(t, empty);
                if (empty || t == null) {
                    setText(null);
                    return;
                }
                setText(t.getName() + " (" + t.getNationality() + ")");
            }
        });
        tripTravellerList.setCellFactory(param -> new ListCell<Traveller>(){
            @Override
            protected void updateItem(Traveller t, boolean empty) {
                super.updateItem(t, empty);
                if (empty || t == null) {
                    setText(null);
                    return;
                }
                setText(t.getName() + " (" + t.getNationality() + ")");
            }
        });
        travellerList.getSelectionModel().selectedItemProperty().addListener((observable, oldValue, newValue) -> {
            if (newValue != null) {
                travellerNameField.setText(newValue.getName());
                travellerContactField.setText(newValue.getContactInfo());
                travellerAgeField.setText(String.valueOf(newValue.getAge()));
                travellerNationalityField.setText(newValue.getNationality());
                travellerPassportField.setText(newValue.getPassportNumber());
            } else {
                clearTravellerInputs();
            }
        });

        // ---- Itinerary tab ----
        // Each item is shown with date and time, title, type, price and extras. Selecting an item
        // updates the available extras and fills the form; without a selection it is cleared.
        itemList.setCellFactory(param -> new ListCell<ItineraryItem>(){
            @Override
            protected void updateItem(ItineraryItem i, boolean empty) {
                super.updateItem(i, empty);
                if (empty || i == null) {
                    setText(null);
                    return;
                }
                String extras = i.getExtras().isEmpty() ? "" : " + " + String.join(", ", i.getExtras());
                setText(i.getDateTime() + " - " + i.getTitle() + " (" + i.getType() + ") - €" + i.getPrice() + extras);
            }
        });

        itemList.getSelectionModel().selectedItemProperty().addListener((observable, oldValue, newValue) -> {
            if (logic != null) {
                logic.onItemSelected(newValue);
            }
            if (newValue != null) {
                itemTitleField.setText(newValue.getTitle());
                itemDatePicker.setValue(newValue.getDateTime().toLocalDate());
                itemTimeField.setText(newValue.getDateTime().toLocalTime().toString());
                itemTypeBox.setValue(newValue.getType());
                itemLocationField.setText(newValue.getLocation());
                itemDescriptionField.setText(newValue.getDescription());
                // The price field shows the base price, without extras.
                itemPriceField.setText(String.valueOf(newValue.getBaseItem().getPrice()));
            } else {
                clearItemInputs();
            }
        });

        // ---- Day Overview tab ----
        // Same layout as the itinerary list, but only the time is shown because the day is known.
        dayList.setCellFactory(param -> new ListCell<ItineraryItem>(){
            @Override
            protected void updateItem(ItineraryItem i, boolean empty) {
                super.updateItem(i, empty);
                if (empty || i == null) {
                    setText(null);
                    return;
                }
                String extras = i.getExtras().isEmpty() ? "" : " + " + String.join(", ", i.getExtras());
                setText(i.getDateTime().toLocalTime() + " - " + i.getTitle() + " (" + i.getType() + ") - €" + i.getPrice() + extras);
            }
        });

        // One tab per part of the application.
        Tab tripTab = new Tab("Trip");
        tripTab.setClosable(false);
        tripTab.setContent(buildTripTab());

        Tab travellerTab = new Tab("Travellers");
        travellerTab.setClosable(false);
        travellerTab.setContent(buildTravellerTab());

        Tab itineraryTab = new Tab("Itinerary");
        itineraryTab.setClosable(false);
        itineraryTab.setContent(buildItemTab());

        Tab dayTab = new Tab("Day Overview");
        dayTab.setClosable(false);
        dayTab.setContent(buildDayTab());

        tabs.getTabs().addAll(tripTab,travellerTab,itineraryTab,dayTab);
        setCenter(tabs);

        // Every button forwards its action to the View.
        addTripButton.setOnAction(event -> {
            if (logic != null) {
                logic.onAddTrip(titleField.getText(), destinationField.getText(),startPicker.getValue(),endPicker.getValue(),descriptionField.getText());
            }
        });

        deleteTripButton.setOnAction(event -> {
            if (logic != null) {
                logic.onDeleteTrip(tripList.getSelectionModel().getSelectedItem());
            }
        });

        editTripButton.setOnAction(event -> {
            if (logic != null) {
                logic.onEditTrip(tripList.getSelectionModel().getSelectedItem(), titleField.getText(),destinationField.getText(),startPicker.getValue(),endPicker.getValue(),descriptionField.getText());
            }
        });

        createHolidayButton.setOnAction(event -> {
            if (logic != null) {
                logic.onCreateStandardHoliday(holidayBox.getValue());
            }
        });

        addTravellerButton.setOnAction(event -> {
            if (logic != null) {
                logic.onAddTraveller(travellerNameField.getText(),travellerContactField.getText(),travellerAgeField.getText(),travellerNationalityField.getText(),travellerPassportField.getText());
            }
        });

        editTravellerButton.setOnAction(event -> {
            if (logic != null) {
                Traveller selected = travellerList.getSelectionModel().getSelectedItem();
                logic.onEditTraveller(selected,travellerNameField.getText(),travellerContactField.getText(),travellerAgeField.getText(),travellerNationalityField.getText(),travellerPassportField.getText());
            }
        });

        deleteTravellerButton.setOnAction(event -> {
            if (logic != null) {
                logic.onDeleteTraveller(travellerList.getSelectionModel().getSelectedItem());
            }
        });

        assignTravellerButton.setOnAction(event -> {
            if (logic != null) {
                logic.onAssignTraveller(travellerList.getSelectionModel().getSelectedItem());
            }
        });

        removeTravellerButton.setOnAction(event -> {
            if (logic != null) {
                logic.onRemoveTravellerFromTrip(tripTravellerList.getSelectionModel().getSelectedItem());
            }
        });

        addItemButton.setOnAction(event -> {
            if (logic != null) {
                logic.onAddItem(itemTitleField.getText(),itemDatePicker.getValue(),itemTimeField.getText(),itemTypeBox.getValue(),itemLocationField.getText(),itemDescriptionField.getText(),itemPriceField.getText());
            }
        });

        editItemButton.setOnAction(event -> {
            if (logic != null) {
                ItineraryItem selected = itemList.getSelectionModel().getSelectedItem();
                logic.onEditItem(selected,itemTitleField.getText(),itemDatePicker.getValue(),itemTimeField.getText(),itemTypeBox.getValue(),itemLocationField.getText(),itemDescriptionField.getText(),itemPriceField.getText());
            }
        });

        deleteItemButton.setOnAction(event -> {
            if (logic != null) {
                logic.onRemoveItem(itemList.getSelectionModel().getSelectedItem());
            }
        });

        addExtraButton.setOnAction(event -> {
            if (logic != null) {
                logic.onAddExtra(itemList.getSelectionModel().getSelectedItem(), extraBox.getValue());
            }
        });

        removeExtraButton.setOnAction(event -> {
            if (logic != null) {
                logic.onRemoveExtra(itemList.getSelectionModel().getSelectedItem(), itemExtrasBox.getValue());
            }
        });

        dayPicker.setOnAction(event -> {
            if (logic != null) {
                logic.onDaySelected(dayPicker.getValue());
            }
        });

        prevDayButton.setOnAction(event -> {
            if (logic != null) {
                shiftDay(-1);
            }
        });

        nextDayButton.setOnAction(event ->{
            if (logic != null) {
                shiftDay(1);
            }
        });

        newTripButton.setOnAction(event -> {
            if (logic != null) {
                tripList.getSelectionModel().clearSelection();
                clearInputs();
            }
        });

        newTravellerButton.setOnAction(event -> {
            if (logic != null) {
                travellerList.getSelectionModel().clearSelection();
                clearTravellerInputs();
            }
        });

        newItemButton.setOnAction(event ->{
            if (logic != null) {
                itemList.getSelectionModel().clearSelection();
                clearItemInputs();
            }
        });
        // Only dates within the selected trip can be picked.
        restrictToSelectedTrip(dayPicker);
        restrictToSelectedTrip(itemDatePicker);

        strategyBox.setOnAction( event -> {
            if (logic != null && !updatingStrategy && strategyBox.getValue()!=null) {
                logic.onChangePricingStrategy(strategyBox.getValue());
            }
        });
        strategyBox.getItems().setAll("Total", "Per person");
        strategyBox.setValue("Total");
        HBox bottomBar = new HBox(16, totalPriceLabel, new Label("Pricing:"), strategyBox);
        bottomBar.setPadding(new Insets(8));
        setBottom(bottomBar);

        deleteTripButton.setDisable(true);
        editTripButton.setDisable(true);
    }

    // Tab to create, edit and delete trips and to create a standard holiday.
    private Node buildTripTab(){
        VBox vbox = new VBox(12);
        vbox.setPadding(new Insets(12));
        GridPane grid = new GridPane();
        grid.setHgap(8);
        grid.setVgap(8);
        grid.add(new Label("Title"), 0, 0);
        grid.add(titleField, 1, 0);
        grid.add(new Label("Destination"), 0, 1);
        grid.add(destinationField, 1, 1);
        grid.add(new Label("Start Date"), 0, 2);
        grid.add(startPicker, 1, 2);
        grid.add(new Label("End Date"), 0, 3);
        grid.add(endPicker, 1, 3);
        grid.add(new Label("Description"), 0, 4);
        grid.add(descriptionField, 1, 4);
        vbox.getChildren().add(grid);
        HBox buttons = new HBox(8,newTripButton,addTripButton,editTripButton,deleteTripButton);
        vbox.getChildren().add(buttons);
        vbox.getChildren().add(new Label("Standard holiday"));
        HBox hbox = new HBox(8,holidayBox,createHolidayButton);
        vbox.getChildren().add(hbox);
        return vbox;
    }

    // Tab to manage travellers and assign them to the selected trip.
    private Node buildTravellerTab(){
        travellerNameField.setPromptText("Name");
        travellerContactField.setPromptText("Contact info");
        travellerAgeField.setPromptText("Age");
        travellerNationalityField.setPromptText("Nationality");
        travellerPassportField.setPromptText("Passport number");

        HBox formButtons = new HBox(8, newTravellerButton,addTravellerButton, editTravellerButton, deleteTravellerButton);

        VBox left = new VBox(8,
                new Label("All travellers"),
                travellerList,
                travellerNameField,
                travellerContactField,
                travellerAgeField,
                travellerNationalityField,
                travellerPassportField,
                formButtons);

        VBox right = new VBox(8,
                new Label("Travellers on selected trip"),
                tripTravellerList,
                assignTravellerButton,
                removeTravellerButton);

        HBox root = new HBox(16, left, right);
        root.setPadding(new Insets(12));
        return root;
    }

    // Tab to manage the itinerary items and their extras.
    private Node buildItemTab(){
        itemTitleField.setPromptText("Title");
        itemTimeField.setPromptText("Time (14:30)");
        itemLocationField.setPromptText("Location");
        itemDescriptionField.setPromptText("Description");
        itemPriceField.setPromptText("Price");
        itemDatePicker.setPromptText("Date");
        itemTypeBox.setPromptText("Type");
        extraBox.setPromptText("Extra");
        itemExtrasBox.setPromptText("Current extras");

        itemTypeBox.getItems().setAll(ItemType.values());
        addExtraButton.setDisable(true);
        removeExtraButton.setDisable(true);

        HBox formButtons = new HBox(8, newItemButton,addItemButton, editItemButton, deleteItemButton);

        HBox extraRow = new HBox(8, extraBox, addExtraButton);
        HBox removeRow = new HBox(8, itemExtrasBox, removeExtraButton);

        VBox left = new VBox(8,
                new Label("Itinerary items"),
                itemList);

        VBox right = new VBox(8,
                itemTitleField,
                itemDatePicker,
                itemTimeField,
                itemTypeBox,
                itemLocationField,
                itemDescriptionField,
                itemPriceField,
                formButtons,
                extraRow,
                removeRow);

        HBox root = new HBox(16, left, right);
        root.setPadding(new Insets(12));
        return root;
    }

    // Tab that shows the items and the total price of one day.
    private Node buildDayTab(){
        dayPicker.setPromptText("Pick a day");
        HBox dayNav = new HBox(8, prevDayButton,dayPicker,nextDayButton);
        VBox root = new VBox(8, new Label("Day overview"), dayNav, dayList, dayTotalLabel);
        root.setPadding(new Insets(12));
        return root;
    }

    // Disables all days outside the period of the selected trip.
    private void restrictToSelectedTrip(DatePicker picker){
        picker.setEditable(false);
        picker.setDayCellFactory(p -> new DateCell(){
            @Override
            public void updateItem(LocalDate item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    return;
                }
                Trip trip = tripList.getSelectionModel().getSelectedItem();
                if (trip == null) {
                    setDisable(true);
                    return;
                }
                setDisable(item.isBefore(trip.getStartDate()) || item.isAfter(trip.getEndDate()));
            }
        });
    }

    // Moves the day overview back or forward, without leaving the trip period.
    private void shiftDay(int days){
        LocalDate current = dayPicker.getValue();
        Trip trip = tripList.getSelectionModel().getSelectedItem();
        if (trip == null || current == null) {
            return;
        }
        LocalDate target = current.plusDays(days);
        if (target.isBefore(trip.getStartDate()) || target.isAfter(trip.getEndDate())){
            return;
        }
        dayPicker.setValue(target);
    }


    // Connects the View after construction, because View and TravelView need each other.
    public void attachLogic(View logic){
        this.logic = logic;
    }

    // Runs immediately when already on the JavaFX thread, otherwise later.
    // This way a delayed "clear" can never empty fields that have just been filled again.
    private void runFx(Runnable action){
        if (Platform.isFxApplicationThread()){
            action.run();
        } else {
            Platform.runLater(action);
        }
    }

    // RenderPort implementation. Platform.runLater() runs UI updates on the JavaFX thread.
    @Override
    public void showTrips(List<Trip> trips) {
        Platform.runLater(()-> {
            Trip prev = tripList.getSelectionModel().getSelectedItem();
            tripList.getItems().setAll(trips);
            if (prev != null && trips.contains(prev)) {
                tripList.getSelectionModel().select(prev);
            }
        });
    }

    // Shows all travellers and keeps the current selection if it still exists.
    @Override
    public void showTravellers(List<Traveller> travellers) {
        Platform.runLater(() ->{
            Traveller prev = travellerList.getSelectionModel().getSelectedItem();
            travellerList.getItems().setAll(travellers);
            if (prev != null && travellers.contains(prev)) {
                travellerList.getSelectionModel().select(prev);
            }
        });
    }

    // Shows the travellers of the selected trip.
    @Override
    public void showTripTravellers(List<Traveller> travellers) {
        Platform.runLater(() -> {
            tripTravellerList.getItems().setAll(travellers);
        });
    }

    // Shows the itinerary items and keeps the current selection if it still exists.
    @Override
    public void showItems(List<ItineraryItem> items) {
        Platform.runLater(() ->{
            ItineraryItem prev = itemList.getSelectionModel().getSelectedItem();
            itemList.getItems().setAll(items);
            if (prev != null && items.contains(prev)) {
                itemList.getSelectionModel().select(prev);
            }
        });
    }

    // Fills the box with extras that can be added; the button is disabled if there are none.
    @Override
    public void showAvailableExtras(List<String> extras) {
        Platform.runLater(() ->{
            extraBox.getItems().setAll(extras);
            addExtraButton.setDisable(extras.isEmpty());
        });
    }

    // Fills the box with extras of the item; the button is disabled if there are none.
    @Override
    public void showItemExtras(List<String> extras) {
        Platform.runLater(() ->{
            itemExtrasBox.getItems().setAll(extras);
            removeExtraButton.setDisable(extras.isEmpty());
        });
    }

    // Shows the items of one day and calculates the total price of that day.
    @Override
    public void showDayOverview(LocalDate date, List<ItineraryItem> items) {
        Platform.runLater(()->{
            dayList.getItems().setAll(items);
            double total = items.stream().mapToDouble(ItineraryItem::getPrice).sum();
            dayTotalLabel.setText("Total: €" + total);
        });
    }

    // Shows the active strategy; the flag stops this from being handled as a user choice.
    @Override
    public void showPricingStrategy(String name){
        Platform.runLater(()->{
            updatingStrategy = true;
            strategyBox.setValue(name);
            updatingStrategy = false;
        });
    }

    // Shows the total price of the trip with two decimals.
    @Override
    public void showTotalPrice(double price) {
        Platform.runLater(() -> totalPriceLabel.setText("Price: €" + String.format("%.2f", price)));
    }

    // Fills the box with the available standard holidays.
    @Override
    public void showStandardHoliday(List<String> names) {
        Platform.runLater(()->{
            holidayBox.getItems().setAll(names);
        });
    }

    // Empties the trip form.
    @Override
    public void clearInputs() {
        runFx(() -> {
            titleField.clear();
            destinationField.clear();
            descriptionField.clear();
            startPicker.setValue(null);
            endPicker.setValue(null);
        });
    }

    // Empties the traveller form.
    @Override
    public void clearTravellerInputs(){
        runFx(()->{
            travellerNameField.clear();
            travellerContactField.clear();
            travellerAgeField.clear();
            travellerNationalityField.clear();
            travellerPassportField.clear();
        });
    }

    // Empties the itinerary item form.
    @Override
    public void clearItemInputs(){
        runFx(()->{
            itemTitleField.clear();
            itemTimeField.clear();
            itemLocationField.clear();
            itemDescriptionField.clear();
            itemPriceField.clear();
            itemDatePicker.setValue(null);
            itemTypeBox.setValue(null);
        });
    }

    // Delete and Edit are only enabled when a trip is selected.
    @Override
    public void setActionsEnabled(boolean hasSelection) {
        Platform.runLater(()->{
            deleteTripButton.setDisable(!hasSelection);
            editTripButton.setDisable(!hasSelection);
        });

    }

    // Shows the error message in a pop-up window.
    @Override
    public void showError(String message) {
        Platform.runLater(() -> {
            new Alert(Alert.AlertType.ERROR, message).showAndWait();
        });
    }
}