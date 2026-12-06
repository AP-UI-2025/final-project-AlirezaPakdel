package org.example.plantvszombies.Controller;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseEvent;
import org.example.plantvszombies.HelloApplication;

import java.net.URL;
import java.util.ResourceBundle;

public class NightModeController {

    @FXML
    private ResourceBundle resources;

    @FXML
    private URL location;

    @FXML
    private ImageView BackBtn;

    @FXML
    private Label mission1;

    @FXML
    private Label mission2On;

    @FXML
    private Label mission2off;

    @FXML
    private Label mission3Off;

    @FXML
    private Label mission3On;

    @FXML
    void GoBack(MouseEvent event) {
        SoundManager.playClick();
        HelloApplication.switchView("HomePageView.fxml");
    }

    @FXML
    void initialize() {
        int level = HelloController.logInPlayer != null ? HelloController.logInPlayer.getLevel() : 0;
        boolean m2Unlocked = level >= 4;
        boolean m3Unlocked = level >= 5;

        mission2On.setVisible(m2Unlocked);
        mission2off.setVisible(!m2Unlocked);
        mission3On.setVisible(m3Unlocked);
        mission3Off.setVisible(!m3Unlocked);

        assert BackBtn != null : "fx:id=\"BackBtn\" was not injected: check your FXML file 'NightModeView.fxml'.";
    }

    public void mission1(MouseEvent mouseEvent) {
        SoundManager.playClick();
        HelloApplication.switchView("NightLevelOneView.fxml");
    }

    public void mission2(MouseEvent mouseEvent) {
        if (HelloController.logInPlayer != null && HelloController.logInPlayer.getLevel() >= 4) {
            SoundManager.playClick();
            HelloApplication.switchView("NightLevelTwoView.fxml");
        }
    }

    public void mission3(MouseEvent mouseEvent) {
        if (HelloController.logInPlayer != null && HelloController.logInPlayer.getLevel() >= 5) {
            SoundManager.playClick();
            HelloApplication.switchView("NightLevelThreeView.fxml");
        }
    }
}
