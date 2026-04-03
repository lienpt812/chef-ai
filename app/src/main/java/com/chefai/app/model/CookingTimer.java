package com.chefai.app.model;

public class CookingTimer {
    private final String id;
    private final String label;
    private final int totalSeconds;
    private int remainingSeconds;
    private boolean isRunning;
    private boolean isFinished;

    public CookingTimer(String id, String label, int totalSeconds) {
        this.id = id;
        this.label = label;
        this.totalSeconds = totalSeconds;
        this.remainingSeconds = totalSeconds;
        this.isRunning = false;
        this.isFinished = false;
    }

    public CookingTimer(String id, String label, int totalSeconds, int remainingSeconds, boolean isRunning, boolean isFinished) {
        this.id = id;
        this.label = label;
        this.totalSeconds = totalSeconds;
        this.remainingSeconds = Math.max(0, Math.min(remainingSeconds, totalSeconds));
        this.isRunning = isRunning;
        this.isFinished = isFinished;
    }

    public void tick() {
        if (!isRunning || isFinished) return;
        remainingSeconds--;
        if (remainingSeconds <= 0) {
            remainingSeconds = 0;
            isRunning = false;
            isFinished = true;
        }
    }

    public String getFormattedTime() {
        int h = remainingSeconds / 3600;
        int m = (remainingSeconds % 3600) / 60;
        int s = remainingSeconds % 60;
        if (h > 0) {
            return String.format("%d:%02d:%02d", h, m, s);
        }
        return String.format("%02d:%02d", m, s);
    }

    public float getProgress() {
        if (totalSeconds == 0) return 0;
        return (float) remainingSeconds / totalSeconds;
    }

    // Getters & Setters
    public String getId() { return id; }
    public String getLabel() { return label; }
    public int getTotalSeconds() { return totalSeconds; }
    public int getRemainingSeconds() { return remainingSeconds; }
    public boolean isRunning() { return isRunning; }
    public void setRunning(boolean running) { isRunning = running; }
    public boolean isFinished() { return isFinished; }

    public void setRemainingSeconds(int remainingSeconds) {
        this.remainingSeconds = Math.max(0, Math.min(remainingSeconds, totalSeconds));
    }

    public void setFinished(boolean finished) {
        isFinished = finished;
    }

    public void reset() {
        remainingSeconds = totalSeconds;
        isRunning = false;
        isFinished = false;
    }
}
