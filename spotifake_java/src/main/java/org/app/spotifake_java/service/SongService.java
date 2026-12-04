package org.app.spotifake_java.service;

import org.app.spotifake_java.entity.Genre;
import org.app.spotifake_java.entity.Song;
import org.app.spotifake_java.repository.SongRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class SongService {
    private SongRepository songRepository;

    public SongService(SongRepository songRepository) {
        this.songRepository = songRepository;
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
    public Song newSong(Song song) {
        if (song.getImageUrl() == null || song.getImageUrl().isBlank()) {
            song.setImageUrl("default.png");
        }
        return songRepository.save(song);
    }
    @Transactional
    public void deleteSong(Song song) {
        songRepository.deleteLikesBySongId(song.getId());
        songRepository.delete(song);
    }


    public Song findById(Long id) {
        return songRepository.findById(id).orElse(null);
    }
}


