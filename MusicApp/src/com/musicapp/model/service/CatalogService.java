package com.musicapp.model.service;

import com.musicapp.dao.memory.AlbumDaoInMemory;
import com.musicapp.dao.memory.ArtistDaoInMemory;
import com.musicapp.dao.memory.SongDaoInMemory;
import com.musicapp.model.entity.Album;
import com.musicapp.model.entity.Artist;
import com.musicapp.model.entity.Song;
import java.util.List;
import java.util.stream.Collectors;

public class CatalogService {
    private SongDaoInMemory songDao;
    private AlbumDaoInMemory albumDao;
    private ArtistDaoInMemory artistDao;

    public CatalogService(SongDaoInMemory songDao, AlbumDaoInMemory albumDao, ArtistDaoInMemory artistDao) {
        this.songDao = songDao;
        this.albumDao = albumDao;
        this.artistDao = artistDao;
    }
    
    public List<Song> getAllSongs() { return songDao.findAll(); }
    public List<Album> getAllAlbums() { return albumDao.findAll(); }
    public List<Artist> getAllArtists() { return artistDao.findAll(); }

    public Song addSong(Song song) { return songDao.create(song); }
    public Album addAlbum(Album album) { return albumDao.create(album); }
    public Artist addArtist(Artist artist) { return artistDao.create(artist); }

    public void updateSong(Song song) { songDao.update(song); }
    public void removeSong(Song song) { songDao.delete(song.getId()); }

    public List<Song> searchSongsByTitle(String keyword) {
        return songDao.findAll().stream()
                .filter(s -> s.getTitle().toLowerCase().contains(keyword.toLowerCase()))
                .collect(Collectors.toList());
    }
}
