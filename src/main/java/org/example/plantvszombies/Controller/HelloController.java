package org.example.plantvszombies.Controller;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.TextField;
import org.example.plantvszombies.HelloApplication;
import org.example.plantvszombies.Model.Player;

import java.net.URL;
import java.util.ArrayList;
import java.util.ResourceBundle;

public class HelloController {

    public static ArrayList<Player> allPlayers;
    public static Player logInPlayer;

    @FXML
    private ResourceBundle resources;

    @FXML
    private URL location;

    @FXML
    private TextField PassWord;

    @FXML
    private TextField UserName;

    @FXML
    void Login(ActionEvent event) {
        SoundManager.playClick();
        logInPlayer = PlayerController.LogIn(UserName.getText(), PassWord.getText());
        if (logInPlayer != null) {
            HelloApplication.switchView("HomePageView.fxml");
        } else {
            HelloApplication.showAlert(Alert.AlertType.ERROR, "Login", null, "Invalid username or password!", true);
        }
    }

    @FXML
    void SignUp(ActionEvent event) {
        SoundManager.playClick();
        PlayerController.SignUp(UserName.getText(), PassWord.getText());
    }

    @FXML
    void initialize() {
        MusicPlayer.getInstance().playMenu();
        assert PassWord != null : "fx:id=\"PassWord\" was not injected: check your FXML file 'hello-view.fxml'.";
        assert UserName != null : "fx:id=\"UserName\" was not injected: check your FXML file 'hello-view.fxml'.";
    }
}
