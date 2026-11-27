package org.app.spotifake_java.repository;

import org.app.spotifake_java.entity.Genre;
import org.app.spotifake_java.entity.Song;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SongRepository extends JpaRepository<Song, String> {

    Song findByName(String name);

    List<Song> findAll();

    List<Song> findByGenre(Genre genre);

}
