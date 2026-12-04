package org.app.spotifake_java.repository;

import org.app.spotifake_java.entity.Genre;
import org.app.spotifake_java.entity.Song;
import org.app.spotifake_java.entity.Album;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SongRepository extends JpaRepository<Song, Long> {

    Song findByName(String name);

    List<Song> findAll();

    List<Song> findByGenre(Genre genre);

    Optional<Song> findById(Long id);
    long countByAlbum(Album album);
    long countByGenre(Genre genre);
    List<Song> findByAlbum(Album album);

    @Modifying
    @Query(value = "DELETE FROM likes WHERE id_song = :id", nativeQuery = true)
    void deleteLikesBySongId(@Param("id") Long id);
}


