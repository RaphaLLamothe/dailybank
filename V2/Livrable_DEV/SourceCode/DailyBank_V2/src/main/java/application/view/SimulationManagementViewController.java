package application.view;

import java.io.IOException;
import java.util.ArrayList;

import java.util.List;

import application.DailyBankApp;
import application.DailyBankState;
import application.control.SimulationManagement;
import application.tools.NoSelectionModel;
import application.tools.StageManagement;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.TextField;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.layout.BorderPane;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.WindowEvent;
import model.data.Operation;
import model.data.Simuler;

public class SimulationManagementViewController {


    // Attributs
    private DailyBankState dailyBankState;

    private Stage omStage;

    private SimulationManagement simManag;

    /**
     * Initialisation du contexte
     * @param _omStage la fenêtre parente
     * @param _simManag le contrôleur de simulation
     * @param _dbstate l'état courant de l'application
     */
    public void initContext(Stage _omStage, SimulationManagement _simManag, DailyBankState _dbstate) {
        this.omStage = _omStage;
        this.simManag = _simManag;
        this.dailyBankState = _dbstate;
    }

    /**
     * Configuration de la fenêtre
     */
    public void displayDialog() {
        this.omStage.showAndWait();
    }

    /**
     * Configuration de la fenêtre
     */
	private void configure() {
		this.omStage.setOnCloseRequest(e -> this.closeWindow(e));
	}

    /**
     * Fermeture de la fenêtre
     * @param e l'événement de fermeture
     * @return null
     */
    private Object closeWindow(WindowEvent e) {
        // TODO Auto-generated method stub
            this.doCancel();
            e.consume();
            return null;
        
    }


    @FXML
    private TextField simDuree;
    
    @FXML
    private TextField simMontant;


    @FXML
    private TextField simEmprunt;

    @FXML
    private TextField simAssurance;
    
    @FXML
    private CheckBox assuranceIncludedOrNot;

    @FXML
    private Button btnConfirm;
    
    @FXML
    private Button btnCancel;

    @FXML
    private void initialize() {
        simAssurance.setDisable(true);

        assuranceIncludedOrNot.setOnAction(e -> {
            boolean isSelected = assuranceIncludedOrNot.isSelected();
            simAssurance.setDisable(!isSelected);
        });
    }

    @FXML
    private void doSimulation() {
        if (isEverythingAlright()){ 
            try {
                double capital = Double.parseDouble(simMontant.getText());
                int duree = Integer.parseInt(simDuree.getText()) * 12;
                double taux = Double.parseDouble(simEmprunt.getText()) / 100 / 12;
                double tauxAssurance = 0;

                if (assuranceIncludedOrNot.isSelected()) {
                    tauxAssurance = Double.parseDouble(simAssurance.getText()) / 100 / 12;
                }
    
                List<Simuler> donnees = calculEmprunt(duree, capital, taux, tauxAssurance, assuranceIncludedOrNot.isSelected());
                tabAffichage(donnees);
            } catch (NumberFormatException e) {
                System.out.println("Entrer des valeurs numériques valides.");
            }
        } else { 
            System.out.println("\nnope, error in inputs");
        }
    }

    /**
     * Vérification des inputs
     * @return true si tout est correct, false sinon
     */
    private boolean isEverythingAlright() {

        int duree;
        double montant;
        double emprunt;
        double assurance;

        try {
            // On vérifie que les inputs de durée sont bien des nombres positifs
            duree = Integer.parseInt(simDuree.getText().trim());
            if (duree <= 0) {
                System.out.println("duree input negative");
                throw new NumberFormatException();
            }
        } catch (NumberFormatException e) {

            this.simDuree.requestFocus();
            this.simDuree.getStyleClass().add("borderred");
            return false;
        }

        try {
            // On vérifie que les inputs de montant sont bien des nombres positifs
            montant = Double.parseDouble(simMontant.getText().trim());
            if (montant <= 0) {
                System.out.println("montant input negative");
                throw new NumberFormatException();
            }
        } catch (NumberFormatException e) {
            this.simMontant.requestFocus();
            this.simMontant.getStyleClass().add("borderred");
            return false;
        }

        try {
            // On vérifie que les inputs d'emprunt sont bien des nombres positifs
            emprunt = Double.parseDouble(simEmprunt.getText().trim());
            if (emprunt <= 0) {
                System.out.println("emprunt input negative");
                throw new NumberFormatException();
            }
        } catch (NumberFormatException e) {
            this.simEmprunt.requestFocus();
            this.simEmprunt.getStyleClass().add("borderred");
            return false;
        }
        
        if (assuranceIncludedOrNot.isSelected()) {
            try {
                // On vérifie que les inputs d'assurance sont bien des nombres positifs
                assurance = Double.parseDouble(simAssurance.getText().trim());
                if (assurance <= 0) {
                    System.out.println("assurance input negative");
                    throw new NumberFormatException();
                }
            } catch (NumberFormatException e) {
                this.simAssurance.requestFocus();
                this.simAssurance.getStyleClass().add("borderred");
                return false;
            }
        }
        
        return true;
    }


    /**
     * Affichage de la simulation
     */
    private void tabAffichage(List<Simuler> donnees) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("simulationshow.fxml"));
            Parent root = loader.load();
            TabViewController controller = loader.getController();
            controller.setDonneesEmprunt(donnees);
            Stage stage = new Stage();
            stage.setTitle("Votre Simulation");
            stage.setScene(new Scene(root));
            stage.setResizable(false);
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
        }
        }

    private List<Simuler> calculEmprunt(int duree, double cap, double taux,double assurance, boolean inclureAssurance){
        List<Simuler> donnees = new ArrayList<>();
        double mensu = cap * taux / (1- Math.pow(1 + taux, -duree));
        double assuranceMensu = inclureAssurance ? cap * assurance : 0;
        mensu = inclureAssurance ? mensu += assuranceMensu : mensu;

        double capRes = cap;
        for (int i = 1; i <= duree; i++){
            double interets = capRes * taux;
            double capRem = mensu - interets;
            capRes  -= capRem;
            donnees.add(new Simuler(i, capRes, interets, mensu, capRem, assuranceMensu));
        }
        return donnees;
    }

    @FXML
    private void doCancel() { 
        Stage stage = (Stage) btnCancel.getScene().getWindow();
        stage.close();
    }

}
