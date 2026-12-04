package org.app.spotifake_java.service;

import org.app.spotifake_java.entity.Genre;
import org.app.spotifake_java.repository.GenreRepository;
import org.app.spotifake_java.repository.SongRepository;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class GenreService {
    private final GenreRepository genreRepository;
    private final SongRepository songRepository;

    public GenreService(GenreRepository genreRepository, SongRepository songRepository) {
        this.genreRepository = genreRepository;
        this.songRepository = songRepository;
    }

    @Transactional(readOnly = true)
    public List<Genre> findAll() {
        return genreRepository.findAll();
    }
    @Transactional
    public Genre save(Genre genre) {
        String name = genre.getName() == null ? "" : genre.getName().trim();
        if (name.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Il nome del genere è obbligatorio.");
        }
        if (genreRepository.findAll().stream().anyMatch(g -> g.getName().equalsIgnoreCase(name))) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Genere già esistente.");
        }
        return genreRepository.save(Genre.builder().name(name).build());
    }

    @Transactional
    public void deleteById(Long id) {
        Genre genre = genreRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Genere non trovato."));
        if (songRepository.countByGenre(genre) > 0) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Il genere è usato da dei brani e non può essere rimosso.");
        }
        genreRepository.delete(genre);
    }
}
