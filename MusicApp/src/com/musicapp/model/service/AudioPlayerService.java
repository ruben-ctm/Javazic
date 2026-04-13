package com.musicapp.model.service;

import javax.sound.sampled.*;
import java.io.File;
import java.io.IOException;

public class AudioPlayerService {
    private Clip currentClip;
    private String currentPlayingTitle;
    private String currentPlayingArtist;
    private boolean isPaused = false;
    private long pausedPosition = 0;

    public void play(String filePath, String title, String artist) {
        stop(); 
        
        if (filePath == null || filePath.trim().isEmpty()) {
            throw new IllegalArgumentException("Aucun fichier audio associé pour le titre : " + title);
        }

        try {
            File audioFile = new File(filePath);
            if (!audioFile.exists()) {
                throw new IllegalArgumentException("Fichier introuvable : " + audioFile.getAbsolutePath());
            }

            AudioInputStream audioStream = AudioSystem.getAudioInputStream(audioFile);
            AudioFormat format = audioStream.getFormat();
            DataLine.Info info = new DataLine.Info(Clip.class, format);

            currentClip = (Clip) AudioSystem.getLine(info);
            currentClip.open(audioStream);
            currentClip.start();
            currentPlayingTitle = title;
            currentPlayingArtist = artist;
            isPaused = false;

        } catch (UnsupportedAudioFileException e) {
            throw new IllegalArgumentException("Format non supporté par Java Standard (utiliser du .wav)");
        } catch (IOException | LineUnavailableException e) {
            throw new RuntimeException("Erreur matérielle audio : " + e.getMessage());
        }
    }

    public void pause() {
        if (currentClip != null && currentClip.isRunning()) {
            pausedPosition = currentClip.getMicrosecondPosition();
            currentClip.stop();
            isPaused = true;
        }
    }

    public void resume() {
        if (currentClip != null && isPaused) {
            currentClip.setMicrosecondPosition(pausedPosition);
            currentClip.start();
            isPaused = false;
        }
    }
    
    public void setLoopPosition(boolean loop) {
        if (currentClip != null) {
            if (loop) currentClip.loop(javax.sound.sampled.Clip.LOOP_CONTINUOUSLY);
            else currentClip.loop(0);
        }
    }

    public void setVolume(int percent) {
        if (currentClip != null && currentClip.isControlSupported(javax.sound.sampled.FloatControl.Type.MASTER_GAIN)) {
            try {
                javax.sound.sampled.FloatControl gainControl = (javax.sound.sampled.FloatControl) currentClip.getControl(javax.sound.sampled.FloatControl.Type.MASTER_GAIN);
                float volume = (float) percent / 100f;
                float dB = (float) (Math.log(volume == 0 ? 0.0001 : volume) / Math.log(10.0) * 20.0);
                gainControl.setValue(Math.max(gainControl.getMinimum(), Math.min(gainControl.getMaximum(), dB)));
            } catch (IllegalArgumentException e) {
                // Control not supported or other issue, ignore for now
            }
        }
    }

    public void stop() {
        if (currentClip != null) {
            currentClip.stop();
            currentClip.close();
            currentClip = null;
            currentPlayingTitle = null;
            currentPlayingArtist = null;
            isPaused = false;
            pausedPosition = 0;
        }
    }

    public void setPosition(long microsecondPosition) {
        if (currentClip != null) {
            currentClip.setMicrosecondPosition(microsecondPosition);
            if (isPaused) {
                pausedPosition = microsecondPosition;
            }
        }
    }

    public long getPosition() {
        return currentClip != null ? currentClip.getMicrosecondPosition() : 0;
    }

    public long getDuration() {
        return currentClip != null ? currentClip.getMicrosecondLength() : 0;
    }

    public String getCurrentPlayingTitle() { return currentPlayingTitle; }
    public String getCurrentPlayingArtist() { return currentPlayingArtist; }

    public boolean isPlaying() {
        return currentClip != null && currentClip.isRunning();
    }
    
    public boolean isPaused() {
        return isPaused;
    }
    
    public void play(String filePath, String title) {
        play(filePath, title, "Inconnu");
    }
}
