package org.app.spotifake_java.service;

import org.app.spotifake_java.entity.Genre;
import org.app.spotifake_java.entity.Song;
import org.app.spotifake_java.repository.SongRepository;
import org.app.spotifake_java.repository.AlbumRepository;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class SongService {
    private SongRepository songRepository;
    private final AlbumRepository albumRepository;

    public SongService(SongRepository songRepository, AlbumRepository albumRepository) {
        this.songRepository = songRepository;
        this.albumRepository = albumRepository;
    }
    @Transactional(readOnly = true)
    public List<Song> findAll() {
        return songRepository.findAll();
    }
    @Transactional(readOnly = true)
    public Song findByName(String name) {
        return songRepository.findByName(name);
    }
    @Transactional(readOnly = true)
    public List<Song> findByGenre(Genre genre) {
        return songRepository.findByGenre(genre);
    }
    @Transactional
    public void deleteSong(Song song) {
        var album = albumRepository.findByIdForUpdate(song.getAlbum().getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Album non trovato."));
        if (songRepository.countByAlbum(album) <= 1) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Un album deve contenere almeno un brano.");
        }
        songRepository.deleteLikesBySongId(song.getId());
        songRepository.delete(song);
    }


    public Song findById(Long id) {
        return songRepository.findById(id).orElse(null);
    }
}


