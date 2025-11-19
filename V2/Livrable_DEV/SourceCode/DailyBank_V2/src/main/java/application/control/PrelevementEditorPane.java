package application.control;

import application.DailyBankApp;
import application.DailyBankState;
import application.tools.EditionMode;
import application.tools.StageManagement;
import application.view.PrelevementEditorPaneViewController;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.layout.BorderPane;
import javafx.stage.Modality;
import javafx.stage.Stage;
import model.data.PrelevementAutomatique;

/**
 * Classe permettant de générer la fenêtre pour éditer et créer un prélèvement
 */
public class PrelevementEditorPane {

    private Stage pepStage;
    private PrelevementEditorPaneViewController pepViewController;
    private DailyBankState dailyBankState;

    /**
     * Permet de lancer la fenêtre FXML permettant la création ou la modification d'un prélèvement
     * @param _parentStage : fenêtre parente
     * @param _dbstate : état courant de la base de données
     */
    public PrelevementEditorPane(Stage _parentStage, DailyBankState _dbstate) {
        this.dailyBankState = _dbstate;
        try {
            FXMLLoader loader = new FXMLLoader(PrelevementEditorPaneViewController.class.getResource("prelevementeditorpane.fxml"));
            BorderPane root = loader.load();

            Scene scene = new Scene(root, root.getPrefWidth() + 20, root.getPrefHeight() + 10);
            scene.getStylesheets().add(DailyBankApp.class.getResource("application.css").toExternalForm());

            this.pepStage = new Stage();
            this.pepStage.initModality(Modality.WINDOW_MODAL);
            this.pepStage.initOwner(_parentStage);
            StageManagement.manageCenteringStage(_parentStage, this.pepStage);
            this.pepStage.setScene(scene);
            this.pepStage.setTitle("Modification d'un prélèvement automatique");
            this.pepStage.setResizable(false);

            this.pepViewController = loader.getController();
            this.pepViewController.initContext(this.pepStage, this.dailyBankState);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * Affiche le dialogue de l'opération réussie
     * @param prelevement : prélèvement concerné
     * @param em : mode d'édition
     * @return fenêtre d'édition du client 
     */
    public PrelevementAutomatique doPrelevementEditorDialog(PrelevementAutomatique prelevement, EditionMode em) {
        return this.pepViewController.displayDialog(prelevement, em);
    }
}