package org.example.plantvszombies.Controller;

import org.example.plantvszombies.Model.Plant;
import org.example.plantvszombies.Model.Plants.CherryBomb;
import org.example.plantvszombies.Model.Plants.PeaShooter;
import org.example.plantvszombies.Model.Plants.Repeater;
import org.example.plantvszombies.Model.Plants.SnowPea;
import org.example.plantvszombies.Model.Plants.SunFlower;
import org.example.plantvszombies.Model.Plants.WallNut;

import java.util.List;

public class LevelThreeController extends BaseLevelController {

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
                new CardSpec(PlantType.SNOWPEA, "/images/SnowPeaCard.png", 175),
                new CardSpec(PlantType.CHERRYBOMB, "/images/Gilas.png", 150),
                new CardSpec(PlantType.WALLNUT, "/images/wallnutCart.png", 50)
        );
    }

    @Override
    protected boolean hasFallingSuns() {
        return true;
    }

    @Override
    protected int getUnlockCheckLevel() {
        return 2;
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
                scheduleSpawns(2.8, 1, this::spawnConeHeadZombie, false);
            }
            case 1 -> {
                scheduleSpawns(1.5, 3, this::spawnNormalZombie, false);
                scheduleSpawns(2.0, 2, this::spawnConeHeadZombie, false);
            }
            default -> {
                spawnFlagZombie();
                scheduleSpawns(1.2, 3, this::spawnNormalZombie, false);
                scheduleSpawns(1.5, 3, this::spawnConeHeadZombie, true);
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
            case CHERRYBOMB -> spendSun(150) ? new CherryBomb(rowY, colX, gridRow, gridCol) : null;
            case WALLNUT -> spendSun(50) ? new WallNut(rowY, colX, gridRow, gridCol) : null;
            default -> null;
        };
    }
}
