package controller;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.sql.*;
import com.pi.utils.mydatabase;

public class VerifyCodeController {

    @FXML
    private TextField codeField;

    private Connection con = mydatabase.getInstance().getConnection();

    private int userId;

    public void setUserId(int id){
        this.userId = id;
    }

    @FXML
    void verifyCode(ActionEvent event){

        try {

            String sql = "SELECT reset_code, reset_expiration FROM users WHERE id=?";
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setInt(1, userId);
            ResultSet rs = ps.executeQuery();

            if(rs.next()){

                String dbCode = rs.getString("reset_code");
                long expiration = rs.getLong("reset_expiration");

                if(codeField.getText().equals(dbCode)
                        && System.currentTimeMillis() < expiration){

                    FXMLLoader loader = new FXMLLoader(getClass().getResource("/ResetPassword.fxml"));
                    Parent root = loader.load();

                    ResetPasswordController controller = loader.getController();
                    controller.setUserId(userId);

                    Stage stage = (Stage) codeField.getScene().getWindow();
                    stage.setScene(new Scene(root));

                } else {
                    showAlert("Code invalide ou expiré !");
                }
            }

        } catch (Exception e){
            e.printStackTrace();
        }
    }

    private void showAlert(String msg){
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setContentText(msg);
        alert.show();
    }
}