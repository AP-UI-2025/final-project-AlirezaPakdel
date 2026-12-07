package org.example.plantvszombies.Controller;

import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.geometry.Insets;
import javafx.geometry.Point2D;
import javafx.geometry.Pos;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.scene.effect.DropShadow;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseButton;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.util.Duration;
import org.example.plantvszombies.HelloApplication;
import org.example.plantvszombies.Model.Game.GameRoot;
import org.example.plantvszombies.Model.Game.GameState;
import org.example.plantvszombies.Model.Game.TimelineManager;
import org.example.plantvszombies.Model.Plant;
import org.example.plantvszombies.Model.Zombies.ConeHeadZombie;
import org.example.plantvszombies.Model.Zombies.FlagZombie;
import org.example.plantvszombies.Model.Zombies.NewsPaperZombie;
import org.example.plantvszombies.Model.Zombies.NormalZombie;
import org.example.plantvszombies.Model.Zombies.ScreenDoorZombie;

import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.ResourceBundle;

/**
 * Shared level controller handling HUD, seed-card selection, lawn grid,
 * falling suns, wave pacing, and win detection without duplicating timelines.
 */
public abstract class BaseLevelController implements Initializable {

    public enum PlantType {
        PEASHOOTER, SUNFLOWER, REPEATER, SNOWPEA, WALLNUT, CHERRYBOMB,
        PUFFSHROOM, SUNSHROOM, FUMESHROOM, ICESHROOM, SCAREDYSHROOM, DOOMSHROOM, NONE
    }

    protected record CardSpec(PlantType type, String imagePath, int cost) {}

    @FXML
    protected Pane gamePane;

    @FXML
    protected ImageView background;

    private static final double LAWN_GRID_X = 220;
    private static final double LAWN_GRID_Y = 220;

    protected PlantType selectedPlant = PlantType.NONE;
    protected Label waveLabel;
    protected final Random random = new Random();
    private final List<StackPane> cardSlots = new ArrayList<>();
    private StackPane shovelSlot;
    private ImageView shovelIcon;
    private Image shovelImage;
    private Rectangle[][] gridTiles;
    private ImageView dragCursorPreview;
    private ImageView dragTileGhost;
    private Rectangle highlightedTile;
    private boolean dragActive = false;
    private boolean suppressNextClick = false;
    private boolean shovelSelected = false;
    private boolean shovelDragActive = false;
    private boolean suppressShovelClick = false;
    private boolean levelWon = false;

    protected abstract String getBackgroundImagePath();

    protected abstract List<CardSpec> getCardSpecs();

    protected abstract boolean hasFallingSuns();

    protected abstract int getUnlockCheckLevel();

    protected abstract int getWaveCount();

    protected abstract void spawnWaveZombies(int waveIndex);

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        TimelineManager.getInstance().clear();
        GameRoot.setInstance();
        GameState.NewGameState();

        background.setImage(new Image(getClass().getResource(getBackgroundImagePath()).toExternalForm()));
        if (getBackgroundImagePath().toLowerCase().contains("night")) {
            MusicPlayer.getInstance().playNight();
        } else {
            MusicPlayer.getInstance().playDay();
        }
        GameRoot.getInstance().setGamePane(gamePane);

        setupWaveLabel();
        setupPlantBar();
        setupShovelBank();
        setupLawnGrid();
        setupWinChecker();

        if (hasFallingSuns()) {
            Timeline fallingSuns = new Timeline(new KeyFrame(Duration.seconds(7), e -> spawnFallingSun()));
            fallingSuns.setCycleCount(Timeline.INDEFINITE);
            fallingSuns.play();
            TimelineManager.getInstance().add(fallingSuns);
        }

        startWaves();
    }

    private void setupWaveLabel() {
        waveLabel = new Label("Wave 1 / " + getWaveCount());
        waveLabel.setFont(Font.font("Segoe UI", FontWeight.BOLD, 20));
        waveLabel.setTextFill(Color.web("#fff3c4"));
        waveLabel.setPadding(new Insets(8, 16, 8, 16));
        waveLabel.setLayoutX(930);
        waveLabel.setLayoutY(22);
        waveLabel.setStyle(
                "-fx-background-color: rgba(68, 42, 18, 0.90);" +
                "-fx-background-radius: 12;" +
                "-fx-border-color: #d4a64a;" +
                "-fx-border-width: 2;" +
                "-fx-border-radius: 12;" +
                "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.45), 8, 0.2, 0, 2);"
        );
        gamePane.getChildren().add(waveLabel);
    }

    private void setupPlantBar() {
        HBox plantBar = new HBox(10);
        plantBar.setAlignment(Pos.CENTER_LEFT);
        plantBar.setLayoutX(238);
        plantBar.setLayoutY(16);
        plantBar.setPadding(new Insets(8, 14, 8, 14));
        plantBar.setStyle(
                "-fx-background-color: rgba(82, 50, 22, 0.92);" +
                "-fx-background-radius: 14;" +
                "-fx-border-color: #d4a64a;" +
                "-fx-border-width: 2.5;" +
                "-fx-border-radius: 14;" +
                "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.45), 10, 0.2, 0, 3);"
        );

        for (CardSpec spec : getCardSpecs()) {
            ImageView icon = new ImageView(new Image(getClass().getResource(spec.imagePath()).toExternalForm()));
            icon.setFitWidth(52);
            icon.setFitHeight(72);
            icon.setPreserveRatio(false);

            StackPane slot = new StackPane(icon);
            slot.setPadding(new Insets(3));
            slot.setStyle(unselectedCardStyle());
            cardSlots.add(slot);

            final double[] pressStart = new double[2];
            slot.setOnMousePressed(e -> {
                if (e.getButton() != MouseButton.PRIMARY) {
                    return;
                }
                pressStart[0] = e.getSceneX();
                pressStart[1] = e.getSceneY();
                dragActive = false;
                suppressNextClick = false;
            });

            slot.setOnMouseDragged(e -> {
                if (e.getButton() != MouseButton.PRIMARY) {
                    return;
                }
                if (!dragActive) {
                    if (Math.hypot(e.getSceneX() - pressStart[0], e.getSceneY() - pressStart[1]) < 5.0) {
                        return;
                    }
                    startCardDrag(spec, cardSlots.indexOf(slot));
                }
                updateCardDrag(spec, e.getSceneX(), e.getSceneY());
            });

            slot.setOnMouseReleased(e -> {
                if (dragActive) {
                    finishCardDrag(spec, e.getSceneX(), e.getSceneY());
                }
            });

            slot.setOnMouseClicked(e -> {
                if (suppressNextClick) {
                    suppressNextClick = false;
                    return;
                }
                SoundManager.playClick();
                if (shovelSelected) {
                    shovelSelected = false;
                    updateShovelStyle();
                }
                if (selectedPlant == spec.type()) {
                    selectedPlant = PlantType.NONE;
                    updateCardSelectionStyles(-1);
                } else {
                    selectedPlant = spec.type();
                    updateCardSelectionStyles(cardSlots.indexOf(slot));
                }
            });
            plantBar.getChildren().add(slot);
        }

        gamePane.getChildren().add(plantBar);
    }

    private void setupShovelBank() {
        Image bankImg = new Image(getClass().getResource("/images/shovelBank.png").toExternalForm());
        shovelImage = new Image(getClass().getResource("/images/shovel.png").toExternalForm());

        ImageView bankView = new ImageView(bankImg);
        bankView.setFitWidth(76);
        bankView.setFitHeight(76);
        bankView.setPreserveRatio(false);

        shovelIcon = new ImageView(shovelImage);
        shovelIcon.setFitWidth(62);
        shovelIcon.setFitHeight(62);
        shovelIcon.setPreserveRatio(true);

        shovelSlot = new StackPane(bankView, shovelIcon);
        shovelSlot.setLayoutX(755);
        shovelSlot.setLayoutY(20);
        shovelSlot.setPadding(new Insets(3));
        shovelSlot.setStyle(unselectedCardStyle());

        final double[] pressStart = new double[2];
        shovelSlot.setOnMousePressed(e -> {
            if (e.getButton() != MouseButton.PRIMARY) {
                return;
            }
            pressStart[0] = e.getSceneX();
            pressStart[1] = e.getSceneY();
            shovelDragActive = false;
            suppressShovelClick = false;
        });

        shovelSlot.setOnMouseDragged(e -> {
            if (e.getButton() != MouseButton.PRIMARY) {
                return;
            }
            if (!shovelDragActive) {
                if (Math.hypot(e.getSceneX() - pressStart[0], e.getSceneY() - pressStart[1]) < 5.0) {
                    return;
                }
                startShovelDrag();
            }
            updateShovelDrag(e.getSceneX(), e.getSceneY());
        });

        shovelSlot.setOnMouseReleased(e -> {
            if (shovelDragActive) {
                finishShovelDrag(e.getSceneX(), e.getSceneY());
            }
        });

        shovelSlot.setOnMouseClicked(e -> {
            if (suppressShovelClick) {
                suppressShovelClick = false;
                return;
            }
            SoundManager.playShovel();
            selectedPlant = PlantType.NONE;
            updateCardSelectionStyles(-1);
            shovelSelected = !shovelSelected;
            updateShovelStyle();
        });

        gamePane.getChildren().add(shovelSlot);
    }

    private void updateShovelStyle() {
        if (shovelSlot == null) {
            return;
        }
        shovelSlot.setStyle(shovelSelected ? selectedCardStyle() : unselectedCardStyle());
        shovelSlot.setScaleX(shovelSelected ? 1.07 : 1.0);
        shovelSlot.setScaleY(shovelSelected ? 1.07 : 1.0);
        if (shovelIcon != null) {
            shovelIcon.setOpacity(shovelSelected ? 0.45 : 1.0);
        }
    }

    private void startShovelDrag() {
        shovelDragActive = true;
        suppressShovelClick = true;
        selectedPlant = PlantType.NONE;
        updateCardSelectionStyles(-1);
        shovelSelected = true;
        updateShovelStyle();

        dragCursorPreview = new ImageView(shovelImage);
        dragCursorPreview.setFitWidth(66);
        dragCursorPreview.setFitHeight(66);
        dragCursorPreview.setPreserveRatio(true);
        dragCursorPreview.setMouseTransparent(true);
        dragCursorPreview.setRotate(-12);
        dragCursorPreview.setEffect(new DropShadow(10, Color.color(0, 0, 0, 0.55)));
        gamePane.getChildren().add(dragCursorPreview);
        dragCursorPreview.toFront();
    }

    private void updateShovelDrag(double sceneX, double sceneY) {
        if (dragCursorPreview == null) {
            return;
        }
        Point2D pt = gamePane.sceneToLocal(sceneX, sceneY);
        dragCursorPreview.setLayoutX(pt.getX() - 14);
        dragCursorPreview.setLayoutY(pt.getY() - 52);
        dragCursorPreview.toFront();

        clearDragTileHighlight();
        int[] cell = resolveLawnCell(pt);
        if (cell != null && gridTiles != null) {
            int row = cell[0];
            int col = cell[1];
            Rectangle tile = gridTiles[row][col];
            boolean occupied = GameRoot.getInstance().getPlantPlaced(row, col);
            tile.setFill(occupied ? Color.rgb(255, 165, 50, 0.42) : Color.rgb(255, 95, 95, 0.20));
            dragCursorPreview.setOpacity(occupied ? 1.0 : 0.60);
            highlightedTile = tile;
        } else {
            dragCursorPreview.setOpacity(0.85);
        }
    }

    private void finishShovelDrag(double sceneX, double sceneY) {
        shovelDragActive = false;
        clearDragTileHighlight();
        if (dragCursorPreview != null) {
            gamePane.getChildren().remove(dragCursorPreview);
            dragCursorPreview = null;
        }

        Point2D pt = gamePane.sceneToLocal(sceneX, sceneY);
        int[] cell = resolveLawnCell(pt);
        if (cell != null && GameRoot.getInstance().getPlantPlaced(cell[0], cell[1])) {
            digPlantAt(cell[0], cell[1]);
        }
        shovelSelected = false;
        updateShovelStyle();
    }

    private void digPlantAt(int row, int col) {
        ImageView targetView = null;
        Plant targetPlant = null;
        for (Map.Entry<ImageView, Plant> entry : GameState.getInstance().getPlantsClass().entrySet()) {
            Plant p = entry.getValue();
            if (p != null && p.getX() == row && p.getY() == col) {
                targetView = entry.getKey();
                targetPlant = p;
                break;
            }
        }
        if (targetView == null) {
            return;
        }

        for (Timeline ti : new ArrayList<>(targetPlant.getAllTimelines())) {
            TimelineManager.getInstance().remove(ti);
        }
        GameState.getInstance().getPlants().remove(targetView);
        GameState.getInstance().getPlantsClass().remove(targetView);
        GameState.getInstance().getPlantsHealth().remove(targetView);
        GameRoot.getInstance().getGamePane().getChildren().remove(targetView);
        GameRoot.getInstance().setPlantPlaced(row, col, false);
        SoundManager.playShovel();
    }

    private String getPlantPreviewPath(PlantType type) {
        return switch (type) {
            case PEASHOOTER -> "/images/peaShooter.gif";
            case SUNFLOWER -> "/images/sunflower-pvz.gif";
            case REPEATER -> "/images/repeater.gif";
            case SNOWPEA -> "/images/SnowPea.gif";
            case WALLNUT -> "/images/wallnut.gif";
            case CHERRYBOMB -> "/images/cherry_BeforeExplode.gif";
            case PUFFSHROOM -> "/images/puff_ShroomRelax.gif";
            case SUNSHROOM -> "/images/sun_Shroom.gif";
            case FUMESHROOM -> "/images/Fume_ShroomRelax.gif";
            case ICESHROOM -> "/images/ice_Shroom.gif";
            case SCAREDYSHROOM -> "/images/scaredy-shroom.gif";
            case DOOMSHROOM -> "/images/doom-shroom-pvz.gif";
            default -> null;
        };
    }

    private void startCardDrag(CardSpec spec, int slotIndex) {
        dragActive = true;
        suppressNextClick = true;
        if (shovelSelected) {
            shovelSelected = false;
            updateShovelStyle();
        }
        selectedPlant = spec.type();
        updateCardSelectionStyles(slotIndex);

        String previewPath = getPlantPreviewPath(spec.type());
        Image previewImg = previewPath != null
                ? new Image(getClass().getResource(previewPath).toExternalForm())
                : new Image(getClass().getResource(spec.imagePath()).toExternalForm());

        dragTileGhost = new ImageView(previewImg);
        dragTileGhost.setFitWidth(62);
        dragTileGhost.setFitHeight(62);
        dragTileGhost.setPreserveRatio(true);
        dragTileGhost.setMouseTransparent(true);
        dragTileGhost.setOpacity(0.45);
        dragTileGhost.setVisible(false);

        dragCursorPreview = new ImageView(previewImg);
        dragCursorPreview.setFitWidth(66);
        dragCursorPreview.setFitHeight(66);
        dragCursorPreview.setPreserveRatio(true);
        dragCursorPreview.setMouseTransparent(true);
        dragCursorPreview.setOpacity(0.88);
        dragCursorPreview.setEffect(new DropShadow(10, Color.color(0, 0, 0, 0.55)));

        gamePane.getChildren().addAll(dragTileGhost, dragCursorPreview);
        dragCursorPreview.toFront();
    }

    private void updateCardDrag(CardSpec spec, double sceneX, double sceneY) {
        if (dragCursorPreview == null) {
            return;
        }
        Point2D pt = gamePane.sceneToLocal(sceneX, sceneY);
        dragCursorPreview.setLayoutX(pt.getX() - 33);
        dragCursorPreview.setLayoutY(pt.getY() - 33);
        dragCursorPreview.toFront();

        clearDragTileHighlight();
        int[] cell = resolveLawnCell(pt);
        boolean canAfford = GameState.getInstance().getSunPoints() >= spec.cost();

        if (cell != null && gridTiles != null) {
            int row = cell[0];
            int col = cell[1];
            Rectangle tile = gridTiles[row][col];
            boolean empty = !GameRoot.getInstance().getPlantPlaced(row, col);
            if (empty && canAfford) {
                tile.setFill(Color.rgb(155, 255, 130, 0.30));
                if (dragTileGhost != null) {
                    dragTileGhost.setLayoutX(LAWN_GRID_X + col * GameRoot.getInstance().getTILE_WIDTH() + 14);
                    dragTileGhost.setLayoutY(LAWN_GRID_Y + row * GameRoot.getInstance().getTILE_HEIGHT() + 10);
                    dragTileGhost.setVisible(true);
                    dragTileGhost.toFront();
                    dragCursorPreview.toFront();
                }
                dragCursorPreview.setOpacity(0.90);
            } else {
                tile.setFill(Color.rgb(255, 95, 95, 0.28));
                if (dragTileGhost != null) {
                    dragTileGhost.setVisible(false);
                }
                dragCursorPreview.setOpacity(0.45);
            }
            highlightedTile = tile;
        } else {
            if (dragTileGhost != null) {
                dragTileGhost.setVisible(false);
            }
            dragCursorPreview.setOpacity(canAfford ? 0.88 : 0.45);
        }
    }

    private void finishCardDrag(CardSpec spec, double sceneX, double sceneY) {
        dragActive = false;
        clearDragTileHighlight();
        if (dragCursorPreview != null) {
            gamePane.getChildren().remove(dragCursorPreview);
            dragCursorPreview = null;
        }
        if (dragTileGhost != null) {
            gamePane.getChildren().remove(dragTileGhost);
            dragTileGhost = null;
        }

        Point2D pt = gamePane.sceneToLocal(sceneX, sceneY);
        int[] cell = resolveLawnCell(pt);
        if (cell != null && !GameRoot.getInstance().getPlantPlaced(cell[0], cell[1])) {
            placePlantOnTile(spec.type(), cell[0], cell[1]);
        }
        selectedPlant = PlantType.NONE;
        updateCardSelectionStyles(-1);
    }

    private void clearDragTileHighlight() {
        if (highlightedTile != null) {
            highlightedTile.setFill(Color.TRANSPARENT);
            highlightedTile = null;
        }
    }

    private int[] resolveLawnCell(Point2D pt) {
        double relX = pt.getX() - LAWN_GRID_X;
        double relY = pt.getY() - LAWN_GRID_Y;
        if (relX < 0 || relY < 0) {
            return null;
        }
        int col = (int) (relX / GameRoot.getInstance().getTILE_WIDTH());
        int row = (int) (relY / GameRoot.getInstance().getTILE_HEIGHT());
        if (row < 0 || row >= GameRoot.getInstance().getROWS()
                || col < 0 || col >= GameRoot.getInstance().getCOLS()) {
            return null;
        }
        return new int[]{row, col};
    }

    private void placePlantOnTile(PlantType type, int row, int col) {
        if (type == PlantType.NONE || GameRoot.getInstance().getPlantPlaced(row, col)) {
            return;
        }
        double plantY = LAWN_GRID_Y + row * GameRoot.getInstance().getTILE_HEIGHT() + 10;
        double plantX = LAWN_GRID_X + col * GameRoot.getInstance().getTILE_WIDTH() + 14;
        Plant placed = tryPlacePlant(type, plantY, plantX, row, col);
        if (placed != null) {
            if (placed.getImageView() != null) {
                placed.getImageView().setMouseTransparent(true);
            }
            SoundManager.playPlant();
            GameRoot.getInstance().loadSunNum();
            GameState.getInstance().getPlantsClass().put(placed.getImageView(), placed);
            GameRoot.getInstance().setPlantPlaced(row, col, true);
        }
    }

    private String unselectedCardStyle() {
        return "-fx-background-color: rgba(0,0,0,0.25); -fx-background-radius: 8; -fx-border-color: rgba(212,166,74,0.45); -fx-border-width: 1.5; -fx-border-radius: 8; -fx-cursor: hand;";
    }

    private String selectedCardStyle() {
        return "-fx-background-color: rgba(255,215,0,0.25); -fx-background-radius: 8; -fx-border-color: #ffe44d; -fx-border-width: 2.5; -fx-border-radius: 8; -fx-cursor: hand; -fx-effect: dropshadow(gaussian, #ffe44d, 10, 0.4, 0, 0);";
    }

    private void updateCardSelectionStyles(int activeIndex) {
        for (int i = 0; i < cardSlots.size(); i++) {
            StackPane slot = cardSlots.get(i);
            boolean active = (i == activeIndex);
            slot.setStyle(active ? selectedCardStyle() : unselectedCardStyle());
            slot.setScaleX(active ? 1.07 : 1.0);
            slot.setScaleY(active ? 1.07 : 1.0);
        }
    }

    private void setupLawnGrid() {
        GridPane grid = new GridPane();
        grid.setLayoutX(LAWN_GRID_X);
        grid.setLayoutY(LAWN_GRID_Y);
        gamePane.getChildren().add(grid);

        int rows = GameRoot.getInstance().getROWS();
        int cols = GameRoot.getInstance().getCOLS();
        gridTiles = new Rectangle[rows][cols];

        for (int row = 0; row < rows; row++) {
            for (int col = 0; col < cols; col++) {
                Rectangle tile = new Rectangle(
                        GameRoot.getInstance().getTILE_WIDTH(),
                        GameRoot.getInstance().getTILE_HEIGHT()
                );
                tile.setFill(Color.TRANSPARENT);
                grid.add(tile, col, row);
                gridTiles[row][col] = tile;

                final int finalRow = row;
                final int finalCol = col;

                tile.setOnMouseEntered(e -> {
                    if (dragActive || shovelDragActive) {
                        return;
                    }
                    if (shovelSelected && GameRoot.getInstance().getPlantPlaced(finalRow, finalCol)) {
                        tile.setFill(Color.rgb(255, 130, 50, 0.36));
                    } else if (selectedPlant != PlantType.NONE && !GameRoot.getInstance().getPlantPlaced(finalRow, finalCol)) {
                        tile.setFill(Color.rgb(255, 255, 180, 0.22));
                    }
                });
                tile.setOnMouseExited(e -> {
                    if (!dragActive && !shovelDragActive) {
                        tile.setFill(Color.TRANSPARENT);
                    }
                });

                tile.setOnMouseClicked(e -> {
                    tile.setFill(Color.TRANSPARENT);
                    if (shovelSelected) {
                        if (GameRoot.getInstance().getPlantPlaced(finalRow, finalCol)) {
                            digPlantAt(finalRow, finalCol);
                        }
                        shovelSelected = false;
                        updateShovelStyle();
                        return;
                    }
                    if (selectedPlant == PlantType.NONE || GameRoot.getInstance().getPlantPlaced(finalRow, finalCol)) {
                        return;
                    }
                    placePlantOnTile(selectedPlant, finalRow, finalCol);
                    selectedPlant = PlantType.NONE;
                    updateCardSelectionStyles(-1);
                });
            }
        }
    }

    protected abstract Plant tryPlacePlant(PlantType type, double rowY, double colX, int gridRow, int gridCol);

    protected boolean spendSun(int cost) {
        return GameState.getInstance().spendSun(cost);
    }

    private void setupWinChecker() {
        Timeline winChecker = new Timeline(new KeyFrame(Duration.seconds(1), e -> {
            if (!levelWon && !GameState.isIsGameOver()
                    && GameState.getInstance().areAllZombiesSpawned()
                    && GameState.getInstance().getZombies().isEmpty()
                    && GameState.getInstance().getDyingZombiesCount() == 0) {
                levelWon = true;
                SoundManager.playWin();
                TimelineManager.getInstance().clear();
                MusicPlayer.getInstance().playMenu();

                if (HelloController.logInPlayer != null) {
                    PlayerController.increaseWins(HelloController.logInPlayer.getUserName());
                    if (HelloController.logInPlayer.getLevel() == getUnlockCheckLevel()) {
                        PlayerController.increaseLevel(HelloController.logInPlayer.getUserName());
                    }
                    HelloController.logInPlayer = PlayerController.LogIn(
                            HelloController.logInPlayer.getUserName(),
                            HelloController.logInPlayer.getPassword()
                    );
                }

                HelloApplication.showAlert(
                        Alert.AlertType.INFORMATION,
                        "Victory!",
                        "Level Cleared!",
                        "All zombies have been defeated!",
                        false
                );

                HelloApplication.switchView("HomePageView.fxml");
            }
        }));
        winChecker.setCycleCount(Timeline.INDEFINITE);
        winChecker.play();
        TimelineManager.getInstance().add(winChecker);
    }

    private void startWaves() {
        final int total = getWaveCount();
        final int[] currentWave = {0};

        // Start first wave after a short 6-second preparation window
        Timeline firstWaveDelay = new Timeline(new KeyFrame(Duration.seconds(6), ev -> {
            triggerWave(currentWave[0], total);
            currentWave[0]++;

            if (currentWave[0] < total) {
                Timeline waveTimeline = new Timeline(new KeyFrame(Duration.seconds(14), event -> {
                    triggerWave(currentWave[0], total);
                    currentWave[0]++;
                }));
                waveTimeline.setCycleCount(total - 1);
                waveTimeline.play();
                TimelineManager.getInstance().add(waveTimeline);
            }
        }));
        firstWaveDelay.setCycleCount(1);
        firstWaveDelay.play();
        TimelineManager.getInstance().add(firstWaveDelay);
        Timeline groanChecker = new Timeline(new KeyFrame(Duration.seconds(4), e -> {
            if (!GameState.isIsGameOver() && !GameState.getInstance().getZombies().isEmpty() && random.nextDouble() < 0.55) {
                SoundManager.playGroan();
            }
        }));
        groanChecker.setCycleCount(Timeline.INDEFINITE);
        groanChecker.play();
        TimelineManager.getInstance().add(groanChecker);
    }

    private void triggerWave(int waveIndex, int total) {
        if (waveIndex == 0) {
            SoundManager.playAwooga();
        } else if (waveIndex == total - 1) {
            SoundManager.playFinalWave();
            waveLabel.setText("FINAL WAVE!");
            waveLabel.setTextFill(Color.web("#ff7b6b"));
        } else {
            SoundManager.playHugeWave();
            waveLabel.setText("Wave " + (waveIndex + 1) + " / " + total);
            waveLabel.setTextFill(Color.web("#fff3c4"));
        }
        if (waveIndex == 0) {
            waveLabel.setText("Wave 1 / " + total);
            waveLabel.setTextFill(Color.web("#fff3c4"));
        }
        spawnWaveZombies(waveIndex);
    }

    protected void scheduleSpawns(double intervalSeconds, int count, Runnable spawnAction, boolean markFinalAfter) {
        if (count <= 0) {
            if (markFinalAfter) {
                GameState.getInstance().setAllZombiesSpawned(true);
            }
            return;
        }
        Timeline spawner = new Timeline(new KeyFrame(Duration.seconds(intervalSeconds), e -> spawnAction.run()));
        spawner.setCycleCount(count);
        if (markFinalAfter) {
            spawner.setOnFinished(e -> GameState.getInstance().setAllZombiesSpawned(true));
        }
        spawner.play();
        TimelineManager.getInstance().add(spawner);
    }

    private void spawnFallingSun() {
        Image sunImg = new Image(getClass().getResource("/images/Sun.gif").toExternalForm());
        ImageView sun = new ImageView(sunImg);
        sun.setFitWidth(46);
        sun.setFitHeight(46);
        sun.setEffect(new DropShadow(10, Color.GOLD));
        sun.setStyle("-fx-cursor: hand;");

        double startX = 250 + random.nextInt(700);
        sun.setLayoutX(startX);
        sun.setLayoutY(-50);
        gamePane.getChildren().add(sun);

        final Timeline[] holder = new Timeline[1];
        Timeline fall = new Timeline(new KeyFrame(Duration.millis(25), e -> {
            sun.setLayoutY(sun.getLayoutY() + 2);
            if (sun.getLayoutY() >= 680) {
                gamePane.getChildren().remove(sun);
                TimelineManager.getInstance().remove(holder[0]);
            }
        }));
        holder[0] = fall;
        fall.setCycleCount(Timeline.INDEFINITE);
        fall.play();
        TimelineManager.getInstance().add(fall);

        sun.setOnMouseClicked(e -> {
            SoundManager.playSun();
            gamePane.getChildren().remove(sun);
            GameState.getInstance().addSun(25);
            GameRoot.getInstance().loadSunNum();
            TimelineManager.getInstance().remove(holder[0]);
        });
    }

    protected double randomLaneY() {
        return 200 + random.nextInt(5) * 100.0;
    }

    protected void spawnNormalZombie() {
        new NormalZombie(randomLaneY());
    }

    protected void spawnConeHeadZombie() {
        new ConeHeadZombie(randomLaneY());
    }

    protected void spawnFlagZombie() {
        new FlagZombie(randomLaneY());
    }

    protected void spawnScreenDoorZombie() {
        new ScreenDoorZombie(randomLaneY());
    }

    protected void spawnNewsPaperZombie() {
        new NewsPaperZombie(randomLaneY());
    }
}
