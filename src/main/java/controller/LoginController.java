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
import javafx.scene.control.Alert;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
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
    private TextField nomtext;

    @FXML
    private TextField prenomtext;

    @FXML
    private TextField emailtext;

    @FXML
    private TextField numtel;

    @FXML
    private TextField textrole;

    private userservice userservice = new userservice();

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        nomT.setCellValueFactory(new PropertyValueFactory<>("nom"));
        prenomT.setCellValueFactory(new PropertyValueFactory<>("prenom"));
        emailT.setCellValueFactory(new PropertyValueFactory<>("email"));
        numT.setCellValueFactory(new PropertyValueFactory<>("num"));
        roleT.setCellValueFactory(new PropertyValueFactory<>("role"));

        afficherUsers();
    }

    @FXML
    void ajouterdonner(ActionEvent event) {
        ajouteruser();
    }

    public void ajouteruser() {
        try {
            int tel = Integer.parseInt(numtel.getText());

            user u = new user(
                    nomtext.getText(),
                    prenomtext.getText(),
                    emailtext.getText(),
                    tel,
                    textrole.getText()
            );

            userservice.ajouter(u);

            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("Succès");
            alert.setHeaderText("Utilisateur ajouté avec succès");
            alert.show();

            afficherUsers(); // rafraîchir tableau
            clearFields();

            FXMLLoader loader = new FXMLLoader(getClass().getResource("/detaille.fxml"));
            Parent root = loader.load();
            detailleController dc = loader.getController();
            dc.setTextemail(emailtext.getText());
            dc.setTextnom(nomtext.getText());
            dc.setTextprenom(prenomtext.getText());
            emailtext.getScene().setRoot(root);

        } catch (NumberFormatException e) {
            showError("Numéro invalide");
        } catch (SQLException | IOException e) {
            showError(e.getMessage());
        }
    }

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
        textrole.clear();
    }

    private void showError(String msg) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Erreur");
        alert.setHeaderText(msg);
        alert.show();
    }


}
