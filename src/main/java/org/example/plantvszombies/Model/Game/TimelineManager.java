package org.example.plantvszombies.Model.Game;

import javafx.animation.Timeline;

import java.util.ArrayList;
import java.util.List;

public class TimelineManager {
    private static final TimelineManager instance = new TimelineManager();
    private static final List<Timeline> timelines = new ArrayList<>();

    private TimelineManager() {}

    public static TimelineManager getInstance() {
        return instance;
    }

    public void add(Timeline timeline) {
        if (timeline != null && !timelines.contains(timeline)) {
            timelines.add(timeline);
        }
    }

    public void remove(Timeline timeline) {
        if (timeline != null) {
            timeline.stop();
            timelines.remove(timeline);
        }
    }

    public void stopAll() {
        for (Timeline t : new ArrayList<>(timelines)) {
            if (t != null) {
                t.stop();
            }
        }
    }

    public void clear() {
        stopAll();
        timelines.clear();
    }

    public List<Timeline> getTimelines() {
        return timelines;
    }
}
