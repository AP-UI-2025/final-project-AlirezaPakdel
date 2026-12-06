package org.example.plantvszombies.Controller;

import java.net.URL;
import java.util.ResourceBundle;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.input.MouseEvent;
import org.example.plantvszombies.HelloApplication;

public class SettingController {

    @FXML
    private ResourceBundle resources;

    @FXML
    private URL location;

    @FXML
    private Label loss;

    @FXML
    private CheckBox music;

    @FXML
    private CheckBox sfx;

    @FXML
    private Label password;

    @FXML
    private Label score;

    @FXML
    private TextField testTxt;

    @FXML
    private Label userName;

    @FXML
    private Label win;

    @FXML
    void EditPassWord(MouseEvent event) {
        SoundManager.playClick();
        String newPass = testTxt.getText() == null ? "" : testTxt.getText().trim();
        if (newPass.isEmpty()) {
            showWarn("Please enter a new password first.");
            return;
        }
        PlayerController.updatePassword(HelloController.logInPlayer.getUserName(), newPass);
        HelloController.logInPlayer = PlayerController.LogIn(HelloController.logInPlayer.getUserName(), newPass);
        password.setText("Password : " + HelloController.logInPlayer.getPassword());
        testTxt.clear();
    }

    @FXML
    void EditUserName(MouseEvent event) {
        SoundManager.playClick();
        String newUser = testTxt.getText() == null ? "" : testTxt.getText().trim();
        if (newUser.isEmpty()) {
            showWarn("Please enter a new username first.");
            return;
        }
        PlayerController.updateUsername(HelloController.logInPlayer.getUserName(), newUser);
        HelloController.logInPlayer = PlayerController.LogIn(newUser, HelloController.logInPlayer.getPassword());
        userName.setText("UserName : " + HelloController.logInPlayer.getUserName());
        testTxt.clear();
    }

    private void showWarn(String message) {
        HelloApplication.showAlert(Alert.AlertType.WARNING, "Settings", null, message, true);
    }

    @FXML
    void initialize() {
        if (HelloController.logInPlayer != null) {
            userName.setText("UserName : " + HelloController.logInPlayer.getUserName());
            password.setText("Password : " + HelloController.logInPlayer.getPassword());
            win.setText("Wins : " + HelloController.logInPlayer.getWin());
            loss.setText("Losses : " + HelloController.logInPlayer.getLoss());
            score.setText("Score : " + (HelloController.logInPlayer.getWin() * 3 - HelloController.logInPlayer.getLoss()));
        }

        music.setSelected(MusicPlayer.isOn);
        music.setOnAction(event -> {
            SoundManager.playClick();
            if (music.isSelected()) {
                MusicPlayer.getInstance().play();
            } else {
                MusicPlayer.getInstance().stop();
            }
        });

        if (sfx != null) {
            sfx.setSelected(SoundManager.getInstance().isSfxEnabled());
            sfx.setOnAction(event -> {
                SoundManager.getInstance().setSfxEnabled(sfx.isSelected());
                if (sfx.isSelected()) {
                    SoundManager.playClick();
                }
            });
        }

        assert loss != null : "fx:id=\"loss\" was not injected: check your FXML file 'SettingView.fxml'.";
        assert music != null : "fx:id=\"music\" was not injected: check your FXML file 'SettingView.fxml'.";
        assert password != null : "fx:id=\"password\" was not injected: check your FXML file 'SettingView.fxml'.";
        assert score != null : "fx:id=\"score\" was not injected: check your FXML file 'SettingView.fxml'.";
        assert testTxt != null : "fx:id=\"testTxt\" was not injected: check your FXML file 'SettingView.fxml'.";
        assert userName != null : "fx:id=\"userName\" was not injected: check your FXML file 'SettingView.fxml'.";
        assert win != null : "fx:id=\"win\" was not injected: check your FXML file 'SettingView.fxml'.";
    }

    public void GoBack(MouseEvent mouseEvent) {
        SoundManager.playClick();
        HelloApplication.switchView("HomePageView.fxml");
    }
}
