package org.example.plantvszombies.Controller;

import org.example.plantvszombies.Model.Plant;
import org.example.plantvszombies.Model.Plants.PuffShroom;
import org.example.plantvszombies.Model.Plants.SunShroom;

import java.util.List;

public class NightLevelOneController extends BaseLevelController {

    @Override
    protected String getBackgroundImagePath() {
        return "/images/NightBackground.png";
    }

    @Override
    protected List<CardSpec> getCardSpecs() {
        return List.of(
                new CardSpec(PlantType.PUFFSHROOM, "/images/puffShroom_Card.jpg", 0),
                new CardSpec(PlantType.SUNSHROOM, "/images/sunShroom_Card.jpg", 25)
        );
    }

    @Override
    protected boolean hasFallingSuns() {
        return false;
    }

    @Override
    protected int getUnlockCheckLevel() {
        return 3;
    }

    @Override
    protected int getWaveCount() {
        return 3;
    }

    @Override
    protected void spawnWaveZombies(int waveIndex) {
        switch (waveIndex) {
            case 0 -> scheduleSpawns(1.8, 2, this::spawnNormalZombie, false);
            case 1 -> scheduleSpawns(1.5, 3, this::spawnNormalZombie, false);
            default -> {
                spawnFlagZombie();
                scheduleSpawns(1.3, 4, this::spawnNormalZombie, true);
            }
        }
    }

    @Override
    protected Plant tryPlacePlant(PlantType type, double rowY, double colX, int gridRow, int gridCol) {
        return switch (type) {
            case PUFFSHROOM -> new PuffShroom(rowY, colX, gridRow, gridCol);
            case SUNSHROOM -> spendSun(25) ? new SunShroom(rowY, colX, gridRow, gridCol) : null;
            default -> null;
        };
    }
}
