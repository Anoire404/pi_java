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

import javafx.scene.Scene;
import javafx.scene.chart.PieChart;
import javafx.stage.Stage;
import java.io.FileOutputStream;
import com.itextpdf.text.Document;
import com.itextpdf.text.Element;
import com.itextpdf.text.Font;
import com.itextpdf.text.Paragraph;
import com.itextpdf.text.pdf.PdfPTable;
import com.itextpdf.text.pdf.PdfWriter;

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
    @FXML
    private void showStatistique(ActionEvent event) {
        try {
            ObservableList<user> list = FXCollections.observableArrayList(userservice.afficher());

            int adminCount = 0;
            int employeCount = 0;

            for (user u : list) {
                if (u.getRole().equalsIgnoreCase("Admin")) {
                    adminCount++;
                } else if (u.getRole().equalsIgnoreCase("Employe")) {
                    employeCount++;
                }
            }

            PieChart pieChart = new PieChart();
            pieChart.getData().add(new PieChart.Data("Admin", adminCount));
            pieChart.getData().add(new PieChart.Data("Employe", employeCount));

            pieChart.setTitle("Statistique des rôles");

            Stage stage = new Stage();
            stage.setScene(new Scene(pieChart, 500, 400));
            stage.setTitle("Statistique Utilisateurs");
            stage.show();

        } catch (SQLException e) {
            showError(e.getMessage());
        }
    }

    @FXML
    private void exportPDF(ActionEvent event) {

        try {
            Document document = new Document();
            String path = System.getProperty("user.home") + "/Downloads/Users.pdf";
            PdfWriter.getInstance(document, new FileOutputStream(path));
            document.open();

            Font titleFont = new Font(Font.FontFamily.HELVETICA, 18, Font.BOLD);
            Paragraph title = new Paragraph("Liste des Utilisateurs", titleFont);
            title.setAlignment(Element.ALIGN_CENTER);
            document.add(title);
            document.add(new Paragraph(" "));

            PdfPTable pdfTable = new PdfPTable(5);

            pdfTable.addCell("Nom");
            pdfTable.addCell("Prenom");
            pdfTable.addCell("Email");
            pdfTable.addCell("Telephone");
            pdfTable.addCell("Role");

            ObservableList<user> list = FXCollections.observableArrayList(userservice.afficher());

            for (user u : list) {
                pdfTable.addCell(u.getName());
                pdfTable.addCell(u.getPrenom());
                pdfTable.addCell(u.getEmail());
                pdfTable.addCell(String.valueOf(u.getNum()));
                pdfTable.addCell(u.getRole());
            }

            document.add(pdfTable);
            document.close();

            showInfo("PDF exporté avec succès (Users.pdf)");

        } catch (Exception e) {
            showError(e.getMessage());
        }
    }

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
