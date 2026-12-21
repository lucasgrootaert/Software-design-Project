package be.uantwerpen.sd.project.viewfx;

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

public class TravelView extends BorderPane implements RenderPort {
    private View logic;
    private final ListView<Trip> tripList = new ListView<>();
    private final ListView<Traveller> travellerList = new ListView<>();
    private final ListView<Traveller> tripTravellerList = new ListView<>();


    private final TabPane tabs = new TabPane();
    private final TextField titleField = new TextField();
    private final TextField destinationField = new TextField();
    private final TextField descriptionField = new TextField();

    private final TextField travellerNameField = new TextField();
    private final TextField travellerContactField = new TextField();
    private final TextField travellerAgeField = new TextField();
    private final TextField travellerNationalityField = new TextField();
    private final TextField travellerPassportField = new TextField();


    private final DatePicker startPicker = new DatePicker();
    private final DatePicker endPicker = new DatePicker();

    private final Button addTripButton = new Button("Add");
    private final Button deleteTripButton = new Button("Delete");
    private final Button editTripButton = new Button("Edit");

    private final Button addTravellerButton = new Button("Add");
    private final Button editTravellerButton = new Button("Edit");
    private final Button deleteTravellerButton = new Button("Delete");
    private final Button assignTravellerButton = new Button("Assign to trip");
    private final Button removeTravellerButton = new Button("Remove from trip");

    private final ComboBox<String> holidayBox = new ComboBox<>();
    private final Button createHolidayButton = new Button("Create standard holiday");

    public TravelView() {
        setPadding(new Insets(12));
        Label title = new Label("Trips");
        VBox left = new VBox(8,title,tripList);
        left.setPadding(new Insets(8));
        setLeft(left);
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
            } else {
                clearInputs();
            }
        });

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

        Tab tripTab = new Tab("Trip");
        tripTab.setClosable(false);
        tripTab.setContent(buildTripTab());

        Tab travellerTab = new Tab("Travellers");
        travellerTab.setClosable(false);
        travellerTab.setContent(buildTravellerTab());

        Tab itineraryTab = new Tab("Itinerary");
        itineraryTab.setClosable(false);

        Tab dayTab = new Tab("Day Overview");
        dayTab.setClosable(false);

        tabs.getTabs().addAll(tripTab,travellerTab,itineraryTab,dayTab);
        setCenter(tabs);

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

        deleteTripButton.setDisable(true);
        editTripButton.setDisable(true);
    }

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
        HBox buttons = new HBox(8,addTripButton,editTripButton,deleteTripButton);
        vbox.getChildren().add(buttons);
        vbox.getChildren().add(new Label("Standard holiday"));
        HBox hbox = new HBox(8,holidayBox,createHolidayButton);
        vbox.getChildren().add(hbox);
        return vbox;
    }

    private Node buildTravellerTab(){
        travellerNameField.setPromptText("Name");
        travellerContactField.setPromptText("Contact info");
        travellerAgeField.setPromptText("Age");
        travellerNationalityField.setPromptText("Nationality");
        travellerPassportField.setPromptText("Passport number");

        HBox formButtons = new HBox(8, addTravellerButton, editTravellerButton, deleteTravellerButton);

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


    public void attachLogic(View logic){
        this.logic = logic;
    }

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

    @Override
    public void showTripTravellers(List<Traveller> travellers) {
        Platform.runLater(() -> {
            tripTravellerList.getItems().setAll(travellers);
        });
    }

    @Override
    public void showItems(List<ItineraryItem> items) {

    }

    @Override
    public void showDayOverview(LocalDate date, List<ItineraryItem> items) {

    }

    @Override
    public void showTotalPrice(double price) {

    }

    @Override
    public void showStandardHoliday(List<String> names) {
        Platform.runLater(()->{
            holidayBox.getItems().setAll(names);
        });
    }

    @Override
    public void clearInputs() {
        Platform.runLater(() -> {
            titleField.clear();
            destinationField.clear();
            descriptionField.clear();
            startPicker.setValue(null);
            endPicker.setValue(null);
        });
    }

    @Override
    public void clearTravellerInputs(){
        Platform.runLater(()->{
            travellerNameField.clear();
            travellerContactField.clear();
            travellerAgeField.clear();
            travellerNationalityField.clear();
            travellerPassportField.clear();
        });
    }

    @Override
    public void setActionsEnabled(boolean hasSelection) {
        Platform.runLater(()->{
            deleteTripButton.setDisable(!hasSelection);
            editTripButton.setDisable(!hasSelection);
        });

    }

    @Override
    public void showError(String message) {
        Platform.runLater(() -> {
            new Alert(Alert.AlertType.ERROR, message).showAndWait();
        });
    }
}
