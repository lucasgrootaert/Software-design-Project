package be.uantwerpen.sd.project;

import be.uantwerpen.sd.project.controller.TravelController;
import be.uantwerpen.sd.project.model.repository.TripRepository;
import be.uantwerpen.sd.project.view.View;
import be.uantwerpen.sd.project.viewfx.TravelView;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class ViewApp extends Application {
    public static void main(String[] args) {launch(args);}

    public void start(Stage stage) {

        TravelController controller = new TravelController();
        TripRepository repository = TripRepository.getInstance();
        TravelView travelView = new TravelView();

        //controller.createTrip("Rome", "Italie", LocalDate.of(2027,5,1), LocalDate.of(2027,5,7),"test");
        View view = new View(controller,repository,travelView);

        travelView.attachLogic(view);

        stage.setTitle("Travel Planner");
        stage.setScene(new Scene(travelView,960,560));
        stage.show();

    }

}
