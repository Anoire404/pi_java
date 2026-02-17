package controller;

import com.pi.entities.user;
import com.pi.entity.userservice;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;

import java.io.IOException;
import java.net.URL;
import java.sql.SQLException;
import java.util.ResourceBundle;

public class LoginController implements Initializable {

    @FXML
    private TableView<user> table;

    @FXML
    private TableColumn<user, String> nomT;

    @FXML
    private TableColumn<user, String> prenomT;

    @FXML
    private TableColumn<user, String> emailT;

    @FXML
    private TableColumn<user, Integer> numT;

    @FXML
    private TableColumn<user, String> roleT;

    @FXML
    private TableColumn<user, String>  mdpT;

    @FXML
    private TextField nomtext;

    @FXML
    private TextField prenomtext;

    @FXML
    private TextField emailtext;

    @FXML
    private TextField numtel;

    @FXML
    private TextField mdp;

    @FXML
    private ComboBox<String> textrole;

    private userservice userservice = new userservice();

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {

        nomT.setCellValueFactory(new PropertyValueFactory<>("name"));
        prenomT.setCellValueFactory(new PropertyValueFactory<>("prenom"));
        emailT.setCellValueFactory(new PropertyValueFactory<>("email"));
        numT.setCellValueFactory(new PropertyValueFactory<>("num"));
        roleT.setCellValueFactory((new PropertyValueFactory<>("role")));
        textrole.setItems(FXCollections.observableArrayList(
                "Admin",
                "Client",
                "Employe"
        ));
        mdpT.setCellValueFactory(new PropertyValueFactory<>("mdp"));



        afficherUsers();
    }

    // ================== AJOUT ==================

    @FXML
    void ajouterdonner(ActionEvent event) {
        ajouteruser();
    }

    public void ajouteruser() {
        try {
            int tel = Integer.parseInt(numtel.getText());
            String role = textrole.getValue();

            if(role == null){
                showError("Veuillez choisir un rôle");
                return;
            }
            user u = new user(
                    nomtext.getText(),
                    emailtext.getText(),
                    prenomtext.getText(),
                    tel,
                    role,
                    mdp.getText()
            );

            userservice.ajouter(u);

            showInfo("Utilisateur ajouté avec succès");

            afficherUsers();
            clearFields();

        } catch (NumberFormatException e) {
            showError("Numéro invalide");
        } catch (SQLException e) {
            showError(e.getMessage());
        }
    }





    @FXML
    void modifierUser(ActionEvent event) {

        user selectedUser = table.getSelectionModel().getSelectedItem();

        if (selectedUser == null) {
            showError("Veuillez sélectionner un utilisateur à modifier");
            return;
        }

        try {

            FXMLLoader loader = new FXMLLoader(getClass().getResource("/modifier.fxml"));
            Parent root = loader.load();

            modifierControler mc = loader.getController();

            // envoyer utilisateur sélectionné
            mc.setUser(selectedUser);

            nomtext.getScene().setRoot(root);

        } catch (IOException e) {
            showError(e.getMessage());
        }
    }








    // ================== SUPPRESSION ==================

    @FXML
    void supprimerUser(ActionEvent event) {

        user selectedUser = table.getSelectionModel().getSelectedItem();

        if (selectedUser == null) {
            showError("Veuillez sélectionner un utilisateur à supprimer");
            return;
        }

        try {
            userservice.supprimer(selectedUser);  // IMPORTANT
            showInfo("Utilisateur supprimé avec succès");

            afficherUsers(); // rafraîchir tableau

        } catch (SQLException e) {
            showError(e.getMessage());
        }
    }

    // ================== AFFICHAGE ==================

    public void afficherUsers() {
        ObservableList<user> list = FXCollections.observableArrayList();
        try {
            list.addAll(userservice.afficher());
            table.setItems(list);
        } catch (SQLException e) {
            showError(e.getMessage());
        }
    }

    private void clearFields() {
        nomtext.clear();
        prenomtext.clear();
        emailtext.clear();
        numtel.clear();
        textrole.setValue(null);
        mdp.clear();

    }

    private void showError(String msg) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Erreur");
        alert.setHeaderText(msg);
        alert.show();
    }

    private void showInfo(String msg) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Succès");
        alert.setHeaderText(msg);
        alert.show();
    }
}
