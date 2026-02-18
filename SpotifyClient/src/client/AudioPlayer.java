package client;

import javazoom.jl.player.advanced.AdvancedPlayer;
import javazoom.jl.player.advanced.PlaybackEvent;
import javazoom.jl.player.advanced.PlaybackListener;

import java.io.*;

/**
 * AudioPlayer.java
 * Lecteur audio côté client utilisant JLayer (jlayer-1.0.1.jar).
 * Gère : play, pause, stop, seek, progression.
 *
 * IMPORTANT : AdvancedPlayer de JLayer n'a PAS de méthode getFramesPlayed().
 * On utilise PlaybackEvent.getFrame() dans le callback playbackFinished
 * pour connaître la dernière frame jouée lors d'un arrêt.
 */
public class AudioPlayer {

    private AdvancedPlayer player;
    private Thread         playThread;
    private byte[]         currentData;

    private volatile boolean paused  = false;
    private volatile boolean stopped = false;

    // Position en frames (mémorisée à chaque arrêt via PlaybackEvent.getFrame())
    private volatile int lastKnownFrame = 0;
    private volatile int pauseFrame     = 0;

    // Callbacks pour l'UI
    private Runnable onFinished;
    private Runnable onStarted;

    public void setOnFinished(Runnable r) { this.onFinished = r; }
    public void setOnStarted(Runnable r)  { this.onStarted  = r; }

    /** Lance la lecture depuis le début */
    public synchronized void play(byte[] data) {
        stop();
        this.currentData     = data;
        this.stopped         = false;
        this.paused          = false;
        this.lastKnownFrame  = 0;
        this.pauseFrame      = 0;
        startPlayThread(0);
    }

    /** Démarre un thread de lecture depuis la frame startFrame */
    private void startPlayThread(final int startFrame) {
        final int baseFrame = startFrame;
        playThread = new Thread(() -> {
            try {
                ByteArrayInputStream bais = new ByteArrayInputStream(currentData);
                player = new AdvancedPlayer(bais);

                player.setPlayBackListener(new PlaybackListener() {
                    @Override
                    public void playbackStarted(PlaybackEvent evt) {
                        if (onStarted != null) onStarted.run();
                    }

                    @Override
                    public void playbackFinished(PlaybackEvent evt) {
                        // evt.getFrame() = nombre de frames jouées DANS cette session
                        // La position absolue = baseFrame + evt.getFrame()
                        lastKnownFrame = baseFrame + evt.getFrame();

                        if (!stopped && !paused && onFinished != null) {
                            onFinished.run();
                        }
                    }
                });

                // Jouer de startFrame jusqu'à la fin du fichier
                player.play(startFrame, Integer.MAX_VALUE);

            } catch (Exception e) {
                if (!stopped) {
                    System.out.println("Erreur lecture audio : " + e.getMessage());
                }
            }
        });
        playThread.setDaemon(true);
        playThread.start();
    }

    /**
     * Pause / Reprise.
     * JLayer ne supporte pas la pause native : on arrête le player
     * et on mémorise la position (lastKnownFrame) pour reprendre.
     */
    public synchronized void togglePause() {
        if (currentData == null) return;

        if (!paused) {
            // === PAUSE ===
            paused     = true;
            // Arrêter le player → cela déclenche playbackFinished → met à jour lastKnownFrame
            if (player != null) {
                player.stop();
            }
            // Petite attente pour que playbackFinished soit appelé
            try { Thread.sleep(100); } catch (InterruptedException ignored) {}
            pauseFrame = lastKnownFrame;
            System.out.println("⏸ Pause à frame " + pauseFrame);

        } else {
            // === REPRISE ===
            paused  = false;
            stopped = false;
            startPlayThread(pauseFrame);
            System.out.println("▶ Reprise depuis frame " + pauseFrame);
        }
    }

    /** Arrête définitivement la lecture */
    public synchronized void stop() {
        stopped = true;
        paused  = false;
        if (player != null) {
            player.stop();
            player.close();
            player = null;
        }
        if (playThread != null && playThread.isAlive()) {
            playThread.interrupt();
        }
        lastKnownFrame = 0;
        pauseFrame     = 0;
    }

    /**
     * Seek approximatif : avance / recule de N secondes.
     * ~38 frames ≈ 1 seconde en MP3 128kbps.
     */
    public synchronized void seek(int seconds) {
        if (currentData == null) return;

        boolean wasPaused  = paused;
        int     current    = paused ? pauseFrame : lastKnownFrame;
        int     newFrame   = Math.max(0, current + seconds * 38);

        // Arrêter proprement
        stopped = true;
        paused  = false;
        if (player != null) {
            player.stop();
            player.close();
            player = null;
        }
        if (playThread != null && playThread.isAlive()) {
            playThread.interrupt();
        }

        lastKnownFrame = newFrame;
        pauseFrame     = newFrame;
        stopped        = false;
        paused         = wasPaused;

        if (!paused) {
            startPlayThread(newFrame);
        }
        System.out.println("⏩ Seek → frame " + newFrame);
    }

    /** True si une lecture est en cours */
    public boolean isPlaying() {
        return !paused && !stopped && playThread != null && playThread.isAlive();
    }

    public boolean isPaused()  { return paused;  }
    public boolean isStopped() { return stopped; }

    /**
     * Progression en pourcentage (0–100), approximative.
     * Basée sur lastKnownFrame vs estimation du total.
     */
    public int getProgressPercent() {
        if (currentData == null) return 0;
        int current = paused ? pauseFrame : lastKnownFrame;
        int total   = estimateTotalFrames();
        return (int) Math.min(100, (current * 100L) / Math.max(1, total));
    }

    /**
     * Estimation du nombre total de frames MP3.
     * ~416 bytes/frame à 128 kbps (taille approximative).
     */
    private int estimateTotalFrames() {
        if (currentData == null) return 1;
        return Math.max(1, currentData.length / 416);
    }
}
