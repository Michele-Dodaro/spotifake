package org.app.spotifake_java.service;

import org.app.spotifake_java.entity.Album;
import org.app.spotifake_java.entity.Genre;
import org.app.spotifake_java.entity.Person;
import org.app.spotifake_java.repository.AlbumRepository;
import org.app.spotifake_java.repository.SongRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class AlbumService {
    private final AlbumRepository albumRepository;
    private final SongRepository songRepository;

    public AlbumService(AlbumRepository albumRepository, SongRepository songRepository) {
        this.albumRepository = albumRepository;
        this.songRepository = songRepository;
    }

    @Transactional(readOnly = true)
    public List<Album> findAll() {
        return albumRepository.findAll();
    }

    @Transactional(readOnly = true)
    public List<Album> findByPerson(Person person) {
        return albumRepository.findByPerson(person);
    }

    @Transactional(readOnly = true)
    public Album findByName(String name) {
        return albumRepository.findByName(name);
    }

    @Transactional(readOnly = true)
    public List<Album> findByGenre(Genre genre) {
        return albumRepository.findByGenre(genre);
    }

    @Transactional(readOnly = true)
    public Album findById(Long id) {
        return albumRepository.findById(id).orElse(null);
    }

    @Transactional
    public void deleteAlbum(Album album) {
        songRepository.findByAlbum(album).forEach(song -> {
            songRepository.deleteLikesBySongId(song.getId());
            songRepository.delete(song);
        });
        albumRepository.delete(album);
    }
}