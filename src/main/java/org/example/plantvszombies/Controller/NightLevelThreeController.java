package org.example.plantvszombies.Controller;

import org.example.plantvszombies.Model.Plant;
import org.example.plantvszombies.Model.Plants.DoomShroom;
import org.example.plantvszombies.Model.Plants.FumeShroom;
import org.example.plantvszombies.Model.Plants.IceShroom;
import org.example.plantvszombies.Model.Plants.PuffShroom;
import org.example.plantvszombies.Model.Plants.ScaredyShroom;
import org.example.plantvszombies.Model.Plants.SunShroom;

import java.util.List;

public class NightLevelThreeController extends BaseLevelController {

    @Override
    protected String getBackgroundImagePath() {
        return "/images/NightBackground.png";
    }

    @Override
    protected List<CardSpec> getCardSpecs() {
        return List.of(
                new CardSpec(PlantType.PUFFSHROOM, "/images/puffShroom_Card.jpg", 0),
                new CardSpec(PlantType.SUNSHROOM, "/images/sunShroom_Card.jpg", 25),
                new CardSpec(PlantType.FUMESHROOM, "/images/Fuume.png", 75),
                new CardSpec(PlantType.ICESHROOM, "/images/Ice.png", 75),
                new CardSpec(PlantType.SCAREDYSHROOM, "/images/pofCard.png", 25),
                new CardSpec(PlantType.DOOMSHROOM, "/images/doomCardpng.png", 125)
        );
    }

    @Override
    protected boolean hasFallingSuns() {
        return false;
    }

    @Override
    protected int getUnlockCheckLevel() {
        return 5;
    }

    @Override
    protected int getWaveCount() {
        return 3;
    }

    @Override
    protected void spawnWaveZombies(int waveIndex) {
        switch (waveIndex) {
            case 0 -> {
                scheduleSpawns(1.8, 2, this::spawnNormalZombie, false);
                scheduleSpawns(2.8, 1, this::spawnScreenDoorZombie, false);
            }
            case 1 -> {
                scheduleSpawns(1.8, 2, this::spawnConeHeadZombie, false);
                scheduleSpawns(2.4, 1, this::spawnNewsPaperZombie, false);
            }
            default -> {
                spawnFlagZombie();
                scheduleSpawns(1.4, 2, this::spawnConeHeadZombie, false);
                scheduleSpawns(1.6, 2, this::spawnScreenDoorZombie, false);
                scheduleSpawns(2.0, 2, this::spawnNewsPaperZombie, true);
            }
        }
    }

    @Override
    protected Plant tryPlacePlant(PlantType type, double rowY, double colX, int gridRow, int gridCol) {
        return switch (type) {
            case PUFFSHROOM -> new PuffShroom(rowY, colX, gridRow, gridCol);
            case SUNSHROOM -> spendSun(25) ? new SunShroom(rowY, colX, gridRow, gridCol) : null;
            case FUMESHROOM -> spendSun(75) ? new FumeShroom(rowY, colX, gridRow, gridCol) : null;
            case ICESHROOM -> spendSun(75) ? new IceShroom(rowY, colX, gridRow, gridCol) : null;
            case SCAREDYSHROOM -> spendSun(25) ? new ScaredyShroom(rowY, colX, gridRow, gridCol) : null;
            case DOOMSHROOM -> spendSun(125) ? new DoomShroom(rowY, colX, gridRow, gridCol) : null;
            default -> null;
        };
    }
}
