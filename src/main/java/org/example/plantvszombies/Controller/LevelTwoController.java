package org.example.plantvszombies.Controller;

import org.example.plantvszombies.Model.Plant;
import org.example.plantvszombies.Model.Plants.PeaShooter;
import org.example.plantvszombies.Model.Plants.Repeater;
import org.example.plantvszombies.Model.Plants.SnowPea;
import org.example.plantvszombies.Model.Plants.SunFlower;

import java.util.List;

public class LevelTwoController extends BaseLevelController {

    @Override
    protected String getBackgroundImagePath() {
        return "/images/DayBackground.png";
    }

    @Override
    protected List<CardSpec> getCardSpecs() {
        return List.of(
                new CardSpec(PlantType.PEASHOOTER, "/images/PeashooterSeedPacket.png", 100),
                new CardSpec(PlantType.SUNFLOWER, "/images/SunflowerSeedPacket.png", 50),
                new CardSpec(PlantType.REPEATER, "/images/repeater_Card.jpg", 200),
                new CardSpec(PlantType.SNOWPEA, "/images/SnowPeaCard.png", 175)
        );
    }

    @Override
    protected boolean hasFallingSuns() {
        return true;
    }

    @Override
    protected int getUnlockCheckLevel() {
        return 1;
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
                scheduleSpawns(3.0, 1, this::spawnConeHeadZombie, false);
            }
            case 1 -> {
                scheduleSpawns(1.6, 2, this::spawnNormalZombie, false);
                scheduleSpawns(2.0, 2, this::spawnConeHeadZombie, false);
            }
            default -> {
                spawnFlagZombie();
                scheduleSpawns(1.3, 3, this::spawnNormalZombie, false);
                scheduleSpawns(1.6, 2, this::spawnConeHeadZombie, true);
            }
        }
    }

    @Override
    protected Plant tryPlacePlant(PlantType type, double rowY, double colX, int gridRow, int gridCol) {
        return switch (type) {
            case PEASHOOTER -> spendSun(100) ? new PeaShooter(rowY, colX, gridRow, gridCol) : null;
            case SUNFLOWER -> spendSun(50) ? new SunFlower(rowY, colX, gridRow, gridCol) : null;
            case REPEATER -> spendSun(200) ? new Repeater(rowY, colX, gridRow, gridCol) : null;
            case SNOWPEA -> spendSun(175) ? new SnowPea(rowY, colX, gridRow, gridCol) : null;
            default -> null;
        };
    }
}
