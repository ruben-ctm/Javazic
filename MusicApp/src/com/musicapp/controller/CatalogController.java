package com.musicapp.controller;

import com.musicapp.model.entity.Song;
import com.musicapp.model.service.AudioPlayerService;
import com.musicapp.model.service.CatalogService;
import com.musicapp.model.service.AuthService;
import com.musicapp.model.entity.User;
import com.musicapp.model.enums.Role;
import com.musicapp.view.IView;
import java.util.List;
import java.util.Random;

public class CatalogController {
    private CatalogService catalogService;
    private AudioPlayerService audioService;
    private AuthService authService;
    private IView view;
    private boolean isShuffle = false;
    private boolean isLoop = false;
    private int volume = 80;

    public CatalogController(CatalogService catalogService, AudioPlayerService audioService, AuthService authService, IView view) {
        this.catalogService = catalogService;
        this.audioService = audioService;
        this.authService = authService;
        this.view = view;
    }

    public void showAllSongs() {
        List<Song> songs = catalogService.getAllSongs();
        if (songs.isEmpty()) {
            view.displayMessage("Le catalogue est vide.");
            return;
        }
        view.displayMessage("\n=== JAVAZIC CATALOGUE ===");
        for (int i = 0; i < songs.size(); i++) {
            Song s = songs.get(i);
            view.displayMessage((i + 1) + ". " + s.getTitle());
        }
        handleAudioPlayback(songs);
    }

    public void searchSong() {
        String keyword = view.getInput("Titre à rechercher:");
        List<Song> results = catalogService.searchSongsByTitle(keyword);
        if (results.isEmpty()) {
            view.displayMessage("Aucun résultat trouvé.");
        } else {
            for (int i = 0; i < results.size(); i++) {
                view.displayMessage((i + 1) + ". " + results.get(i).getTitle());
            }
            handleAudioPlayback(results);
        }
    }

    public void handleAudioPlayback(List<Song> contextList) {
        if (contextList == null || contextList.isEmpty()) return;
        
        view.displayMessage("\n(Choisissez un numéro pour écouter - Connexion requise)");
        int choice = view.getIntInput("\nChoisir le numéro (0 pour annuler)", 0, contextList.size());
        if (choice == 0) return;
        
        if (!authService.isAuthenticated()) {
            view.displayError("Connectez-vous ou continuez en tant que visiteur !");
            return;
        }

        int currentIndex = choice - 1;
        boolean playing = true;

        while (playing) {
            Song song = contextList.get(currentIndex);
            
            User currentUser = authService.getCurrentUser();
            if (currentUser.getRole() == Role.VISITOR && currentUser.getTotalPlayCount() >= 5) {
                view.displayError("\nLimite d'écoute atteinte (5 titres). Inscrivez-vous pour continuer !");
                return;
            }

            view.displayMessage("\n▶ EN LECTURE : " + song.getTitle());
            audioService.play(song.getFilePath(), song.getTitle());
            audioService.setVolume(volume);
            audioService.setLoopPosition(isLoop);
            
            // Increment visitor/user stats
            currentUser.setTotalPlayCount(currentUser.getTotalPlayCount() + 1);
            song.setPlayCount(song.getPlayCount() + 1);
            catalogService.updateSong(song);

            boolean nextAction = false;
            while (!nextAction) {
                view.displayMessage("\nOptions: [n]Suivant, [p]Précédent, [l]Loop("+(isLoop?"ON":"OFF")+"), [s]Shuffle("+(isShuffle?"ON":"OFF")+"), [v+]Vol+, [v-]Vol-, [f]File, [q]Quitter");
                String cmd = view.getInput("Commande:").toLowerCase();
                
                switch (cmd) {
                    case "f":
                        view.displayMessage("\n--- PROCHAINS TITRES ---");
                        for (int i = 1; i <= 4; i++) {
                            int nextIdx;
                            if (isShuffle) nextIdx = new Random().nextInt(contextList.size());
                            else nextIdx = (currentIndex + i) % contextList.size();
                            view.displayMessage(i + ". " + contextList.get(nextIdx).getTitle());
                        }
                        break;
                    case "n": 
                        if (isShuffle) currentIndex = new Random().nextInt(contextList.size());
                        else currentIndex = (currentIndex + 1) % contextList.size();
                        nextAction = true; 
                        break;
                    case "p":
                        currentIndex = (currentIndex - 1 + contextList.size()) % contextList.size();
                        nextAction = true;
                        break;
                    case "l":
                        if (authService.getCurrentUser().getRole() == Role.VISITOR) {
                            view.displayError("\nInscrivez-vous gratuitement pour activer la lecture en boucle !");
                            break;
                        }
                        isLoop = !isLoop;
                        audioService.setLoopPosition(isLoop);
                        view.displayMessage("Loop: " + (isLoop ? "Activé" : "Désactivé"));
                        break;
                    case "s":
                        isShuffle = !isShuffle;
                        view.displayMessage("Shuffle: " + (isShuffle ? "Activé" : "Désactivé"));
                        break;
                    case "v+":
                        volume = Math.min(100, volume + 10);
                        audioService.setVolume(volume);
                        view.displayMessage("Volume: " + volume + "%");
                        break;
                    case "v-":
                        volume = Math.max(0, volume - 10);
                        audioService.setVolume(volume);
                        view.displayMessage("Volume: " + volume + "%");
                        break;
                    case "q":
                        audioService.stop();
                        playing = false;
                        nextAction = true;
                        break;
                    default:
                        view.displayMessage("Commande inconnue.");
                }
            }
        }
    }
}
