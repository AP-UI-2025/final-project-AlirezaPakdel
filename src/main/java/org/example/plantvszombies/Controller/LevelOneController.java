package org.example.plantvszombies.Controller;

import org.example.plantvszombies.Model.Plant;
import org.example.plantvszombies.Model.Plants.PeaShooter;
import org.example.plantvszombies.Model.Plants.SunFlower;

import java.util.List;

public class LevelOneController extends BaseLevelController {

    @Override
    protected String getBackgroundImagePath() {
        return "/images/DayBackground.png";
    }

    @Override
    protected List<CardSpec> getCardSpecs() {
        return List.of(
                new CardSpec(PlantType.PEASHOOTER, "/images/PeashooterSeedPacket.png", 100),
                new CardSpec(PlantType.SUNFLOWER, "/images/SunflowerSeedPacket.png", 50)
        );
    }

    @Override
    protected boolean hasFallingSuns() {
        return true;
    }

    @Override
    protected int getUnlockCheckLevel() {
        return 0;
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
                scheduleSpawns(1.2, 4, this::spawnNormalZombie, true);
            }
        }
    }

    @Override
    protected Plant tryPlacePlant(PlantType type, double rowY, double colX, int gridRow, int gridCol) {
        return switch (type) {
            case PEASHOOTER -> spendSun(100) ? new PeaShooter(rowY, colX, gridRow, gridCol) : null;
            case SUNFLOWER -> spendSun(50) ? new SunFlower(rowY, colX, gridRow, gridCol) : null;
            default -> null;
        };
    }
}
