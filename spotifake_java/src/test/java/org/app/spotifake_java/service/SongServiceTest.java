package org.app.spotifake_java.service;

import org.app.spotifake_java.entity.Album;
import org.app.spotifake_java.entity.Song;
import org.app.spotifake_java.repository.AlbumRepository;
import org.app.spotifake_java.repository.SongRepository;
import org.junit.jupiter.api.Test;
import org.springframework.web.server.ResponseStatusException;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class SongServiceTest {
    @Test
    void cannotDeleteLastTrack() {
        SongRepository songs = mock(SongRepository.class);
        AlbumRepository albums = mock(AlbumRepository.class);
        Album album = Album.builder().id(1L).build();
        Song song = Song.builder().id(2L).album(album).build();
        when(albums.findByIdForUpdate(1L)).thenReturn(Optional.of(album));
        when(songs.countByAlbum(album)).thenReturn(1L);
        SongService service = new SongService(songs, albums);

        assertThrows(ResponseStatusException.class, () -> service.deleteSong(song));
        verify(songs, never()).delete(song);
        when(songs.countByAlbum(album)).thenReturn(2L);
        service.deleteSong(song);
        verify(songs).delete(song);
    }
}
