package org.example.plantvszombies.Controller;

import javafx.fxml.FXML;
import javafx.scene.control.ListView;
import javafx.scene.input.MouseEvent;
import org.example.plantvszombies.HelloApplication;
import org.example.plantvszombies.Model.Player;

import java.net.URL;
import java.util.ArrayList;
import java.util.ResourceBundle;

public class ScoreBoardController {

    @FXML
    private ResourceBundle resources;

    @FXML
    private URL location;

    @FXML
    private ListView<String> PlayersList;

    @FXML
    void initialize() {
        ArrayList<Player> players = PlayerController.loadPlayers();
        players.sort((p1, p2) -> p2.getScore() - p1.getScore());
        int num = 1;
        PlayersList.getItems().clear();
        String currentUsername = HelloController.logInPlayer != null ? HelloController.logInPlayer.getUserName() : null;
        for (Player p : players) {
            PlayersList.getItems().add(String.format("#%d  %s  |  Wins: %d  |  Losses: %d  |  Score: %d",
                    num, p.getUserName(), p.getWin(), p.getLoss(), p.getScore()));
            if (currentUsername != null && currentUsername.equals(p.getUserName())) {
                PlayersList.getSelectionModel().select(num - 1);
            }
            num++;
        }

        assert PlayersList != null : "fx:id=\"PlayersList\" was not injected: check your FXML file 'ScoreBoardView.fxml'.";
    }

    public void GoBack(MouseEvent mouseEvent) {
        SoundManager.playClick();
        HelloApplication.switchView("HomePageView.fxml");
    }
}
