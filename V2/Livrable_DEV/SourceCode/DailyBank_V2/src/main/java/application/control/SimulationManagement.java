package application.control;

import application.DailyBankApp;
import application.DailyBankState;
import application.tools.ConstantesIHM;
import application.tools.StageManagement;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.layout.BorderPane;
import javafx.stage.Modality;
import javafx.stage.Stage;
import model.data.Simuler;
import application.view.SimulationManagementViewController;

public class SimulationManagement {
    
	// Attributs
    private Stage omStage;
    private DailyBankState dailyBankState;
    SimulationManagementViewController smvc;
	Simuler simPro;

	/**
	 * Constructeur
	 * @param _parentStage la fenêtre parente
	 * @param _dbstate l'état courant de l'application
	 */
    public SimulationManagement(Stage _parentStage, DailyBankState _dbstate) {

        this.dailyBankState = _dbstate;

        try {
            FXMLLoader loader = new FXMLLoader(
				SimulationManagementViewController.class.getResource("simulationmanagement.fxml"));
            BorderPane root = loader.load();
            
            			Scene scene = new Scene(root, 900 + 20, 350 + 10);
			scene.getStylesheets().add(DailyBankApp.class.getResource("application.css").toExternalForm());

			this.omStage = new Stage();
			this.omStage.initModality(Modality.WINDOW_MODAL);
			this.omStage.initOwner(_parentStage);
			StageManagement.manageCenteringStage(_parentStage, this.omStage);
			this.omStage.setScene(scene);
			this.omStage.setTitle("Fenêtre de simulation");
			this.omStage.setResizable(false);

			this.smvc = loader.getController();
			this.smvc.initContext(this.omStage, this, _dbstate);

		} catch (Exception e) {
			e.printStackTrace();
		}
    }

    
	/** Permet d'afficher la fenêtre de dialogue
	 * 
	 */
	public void doOperationsManagementDialog() {
		this.omStage.showAndWait();
	}
}