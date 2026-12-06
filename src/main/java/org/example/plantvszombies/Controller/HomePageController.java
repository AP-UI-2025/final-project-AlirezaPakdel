package org.example.plantvszombies.Controller;

import javafx.fxml.FXML;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseEvent;
import org.example.plantvszombies.HelloApplication;

import java.net.URL;
import java.util.ResourceBundle;

public class HomePageController {

    @FXML
    private ImageView isNightModeUnlock;

    @FXML
    private ResourceBundle resources;

    @FXML
    private URL location;

    @FXML
    private ImageView DayMode;

    @FXML
    private ImageView Info;

    @FXML
    private ImageView NightMode;

    @FXML
    private ImageView Seting;

    @FXML
    void GoToDayMode(MouseEvent event) {
        SoundManager.playClick();
        HelloApplication.switchView("DayModeView.fxml");
    }

    @FXML
    void GoToNightMode(MouseEvent event) {
        if (HelloController.logInPlayer != null && HelloController.logInPlayer.getLevel() > 2) {
            SoundManager.playClick();
            HelloApplication.switchView("NightModeView.fxml");
        }
    }

    @FXML
    void GoToSetting(MouseEvent event) {
        SoundManager.playClick();
        HelloApplication.switchView("SettingView.fxml");
    }

    @FXML
    void GoToUserInformation(MouseEvent event) {
        SoundManager.playClick();
        HelloApplication.switchView("ScoreBoardView.fxml");
    }

    public void LogOut(MouseEvent mouseEvent) {
        SoundManager.playClick();
        HelloController.logInPlayer = null;
        HelloApplication.switchView("hello-view.fxml");
    }

    @FXML
    void initialize() {
        MusicPlayer.getInstance().playMenu();
        if (HelloController.logInPlayer != null && HelloController.logInPlayer.getLevel() > 2) {
            isNightModeUnlock.setVisible(false);
        }

        assert DayMode != null : "fx:id=\"DayMode\" was not injected: check your FXML file 'HomePageView.fxml'.";
        assert Info != null : "fx:id=\"Info\" was not injected: check your FXML file 'HomePageView.fxml'.";
        assert NightMode != null : "fx:id=\"NightMode\" was not injected: check your FXML file 'HomePageView.fxml'.";
        assert Seting != null : "fx:id=\"Seting\" was not injected: check your FXML file 'HomePageView.fxml'.";
    }
}
