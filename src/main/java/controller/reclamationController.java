package controller;

import com.pi.entities.Activite;
import com.pi.entities.Reclamation;
import com.pi.entity.ReclamationService;
import com.pi.utils.SessionManager;
import com.pi.utils.mydatabase;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.VBox;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class reclamationController {

    // TABLE ACTIVITES
    @FXML private TableView<Activite> tableActivites;
    @FXML private TableColumn<Activite,String> colNom;
    @FXML private TableColumn<Activite,String> colLieu;
    @FXML private TableColumn<Activite,Void> colActionActivite;

    // ZONE AJOUT
    @FXML private VBox zoneAjout;
    @FXML private TextArea txtDescription;

    // TABLE RECLAMATIONS
    @FXML private TableView<Reclamation> tableReclamations;
    @FXML private TableColumn<Reclamation,String> colActiviteRec;
    @FXML private TableColumn<Reclamation,String> colDescriptionRec;
    @FXML private TableColumn<Reclamation,String> colStatutRec;
    @FXML private TableColumn<Reclamation,Void> colActionRec;

    private int activiteSelectionnee = 0;

    private ReclamationService rs = new ReclamationService();

    // ================= INITIALIZE =================
    @FXML
    public void initialize(){

        colNom.setCellValueFactory(new PropertyValueFactory<>("nom"));
        colLieu.setCellValueFactory(new PropertyValueFactory<>("lieu"));

        colActiviteRec.setCellValueFactory(new PropertyValueFactory<>("activiteNom"));
        colDescriptionRec.setCellValueFactory(new PropertyValueFactory<>("description"));
        colStatutRec.setCellValueFactory(new PropertyValueFactory<>("statut"));

        afficherActivitesClient();
        ajouterBoutonReclamer();
        ajouterBoutonModifier();
    }

    // ================= AFFICHER ACTIVITES =================
    private void afficherActivitesClient(){

        ObservableList<Activite> list = FXCollections.observableArrayList();
        int clientId = SessionManager.getCurrentUser().getId();

        try{
            Connection con = mydatabase.getInstance().getConnection();

            String sql="SELECT a.id,a.nom,a.lieu " +
                    "FROM activite a " +
                    "JOIN participation_demande p ON a.id=p.activite_id " +
                    "WHERE p.client_id=? AND p.statut='ACCEPTEE'";

            PreparedStatement ps=con.prepareStatement(sql);
            ps.setInt(1,clientId);
            ResultSet rs=ps.executeQuery();

            while(rs.next()){
                Activite a=new Activite();
                a.setId(rs.getInt("id"));
                a.setNom(rs.getString("nom"));
                a.setLieu(rs.getString("lieu"));
                list.add(a);
            }

            tableActivites.setItems(list);

        }catch(Exception e){e.printStackTrace();}
    }

    // ================= BOUTON RECLAMER =================
    private void ajouterBoutonReclamer(){

        colActionActivite.setCellFactory(param -> new TableCell<>(){

            private final Button btn=new Button("Réclamer");

            {
                btn.setOnAction(event -> {

                    Activite act=getTableView().getItems().get(getIndex());
                    activiteSelectionnee=act.getId();

                    zoneAjout.setVisible(true);
                });
            }

            @Override
            protected void updateItem(Void item, boolean empty){
                super.updateItem(item,empty);
                setGraphic(empty?null:btn);
            }
        });
    }

    // ================= AJOUTER =================
    @FXML
    private void ajouterReclamation(){

        int clientId=SessionManager.getCurrentUser().getId();

        Reclamation r=new Reclamation(
                clientId,
                activiteSelectionnee,
                txtDescription.getText(),
                "EN_ATTENTE"
        );

        rs.ajouter(r);

        txtDescription.clear();
        zoneAjout.setVisible(false);
    }

    // ================= AFFICHER RECLAMATIONS =================
    @FXML
    private void afficherMesReclamations(){

        ObservableList<Reclamation> list =
                FXCollections.observableArrayList(
                        rs.afficher(SessionManager.getCurrentUser().getId())
                );

        tableReclamations.setItems(list);
    }

    // ================= BOUTON MODIFIER =================
    private void ajouterBoutonModifier(){

        colActionRec.setCellFactory(param -> new TableCell<>(){

            private final Button btn=new Button("Modifier");

            {
                btn.setOnAction(event -> {

                    Reclamation r=getTableView().getItems().get(getIndex());
                    txtDescription.setText(r.getDescription());
                    activiteSelectionnee=r.getActiviteId();
                    zoneAjout.setVisible(true);
                });
            }

            @Override
            protected void updateItem(Void item, boolean empty){
                super.updateItem(item,empty);
                setGraphic(empty?null:btn);
            }
        });
    }
}