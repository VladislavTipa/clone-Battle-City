package com.battlecity;

public class GameLoop implements Runnable {
    private static final long UPDATE_RATE = 1_000_000_000L / 60;

    private final Game game;
    private volatile boolean running;
    private Thread thread;

    public GameLoop(Game game) {
        this.game = game;
    }

    public void start() {
        running = true;
        thread = new Thread(this, "GameLoop");
        thread.setDaemon(true);
        thread.start();
    }

    public void stop() {
        running = false;
    }

    @Override
    public void run() {
        long lastTime = System.nanoTime();
        long lag = 0;

        while (running) {
            long now = System.nanoTime();
            long elapsed = now - lastTime;
            lastTime = now;
            lag += elapsed;

            while (lag >= UPDATE_RATE) {
                try {
                    game.update();
                } catch (Exception e) {
                    e.printStackTrace();
                }
                lag -= UPDATE_RATE;
            }

            game.repaint();

            long sleepTime = (UPDATE_RATE - (System.nanoTime() - now)) / 1_000_000;
            if (sleepTime > 1) {
                try {
                    Thread.sleep(sleepTime - 1);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            }
        }
    }
}
