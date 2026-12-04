package org.app.spotifake_java.service;

import org.app.spotifake_java.entity.Album;
import org.app.spotifake_java.entity.Genre;
import org.app.spotifake_java.entity.Person;
import org.app.spotifake_java.entity.Role;
import org.app.spotifake_java.entity.Song;
import org.app.spotifake_java.repository.AlbumRepository;
import org.app.spotifake_java.repository.GenreRepository;
import org.app.spotifake_java.repository.PersonRepository;
import org.app.spotifake_java.repository.SongRepository;
import org.jaudiotagger.audio.AudioFileIO;
import org.jaudiotagger.audio.mp3.MP3File;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.mockito.MockedStatic;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.transaction.support.TransactionCallback;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.web.server.ResponseStatusException;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class PublicationServiceTest {
    @TempDir Path tempDir;
    AlbumRepository albums = mock(AlbumRepository.class);
    SongRepository songs = mock(SongRepository.class);
    GenreRepository genres = mock(GenreRepository.class);
    PersonRepository persons = mock(PersonRepository.class);
    TransactionTemplate transactions = mock(TransactionTemplate.class);
    PublicationService service;
    Person artist = Person.builder().id(1L).username("artist").role(Role.ARTIST).build();

    @BeforeEach
    void setUp() {
        when(transactions.execute(any())).thenAnswer(invocation -> {
            TransactionCallback<?> callback = invocation.getArgument(0);
            return callback.doInTransaction(null);
        });
        when(persons.findByUsername("artist")).thenReturn(artist);
        when(albums.save(any(Album.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(songs.save(any(Song.class))).thenAnswer(invocation -> invocation.getArgument(0));
        service = new PublicationService(albums, songs, genres, persons, transactions, tempDir);
    }

    @Test
    void rejectsEmptyAlbumsAndNonArtists() throws Exception {
        var image = image();
        assertThrows(ResponseStatusException.class, () -> service.publishAlbum("artist",
                new PublicationService.AlbumRequest("album", List.of()), image, List.of(), List.of()));
        when(persons.findByUsername("artist")).thenReturn(Person.builder().role(Role.ADMIN).build());
        assertThrows(ResponseStatusException.class, () -> service.publishAlbum("artist",
                albumRequest(1L), image, List.of(audio()), List.of(image)));
        verify(albums, never()).save(any());
    }

    @Test
    void publishesTracksWithRequiredImagesAndGenres() throws Exception {
        Genre genre = Genre.builder().id(1L).name("Rock").build();
        when(genres.findById(1L)).thenReturn(Optional.of(genre));
        MP3File mp3 = mock(MP3File.class, RETURNS_DEEP_STUBS);
        when(mp3.getAudioHeader().getTrackLength()).thenReturn(10);
        try (MockedStatic<AudioFileIO> parser = mockStatic(AudioFileIO.class)) {
            parser.when(() -> AudioFileIO.read(any(java.io.File.class))).thenReturn(mp3);
            Album album = service.publishAlbum("artist", albumRequest(1L), image(), List.of(audio()), List.of(image()));
            assertEquals(artist, album.getPerson());
            assertTrue(album.getImageUrl().startsWith("/uploaded-images/"));
            verify(songs).save(argThat(song -> song.getAlbum() == album && song.getGenre() == genre
                    && song.getImageUrl().startsWith("/uploaded-images/") && song.getDuration().toSeconds() == 10));
        }
    }

    @Test
    void rejectsInvalidFilesAndRemovesAlreadyWrittenFiles() throws Exception {
        when(genres.findById(1L)).thenReturn(Optional.of(Genre.builder().id(1L).build()));
        var invalidMp3 = new MockMultipartFile("audio", "not.mp3", "audio/mpeg", new byte[]{1, 2, 3});
        assertThrows(ResponseStatusException.class, () -> service.publishAlbum("artist", albumRequest(1L),
                image(), List.of(invalidMp3), List.of(image())));
        try (var files = Files.walk(tempDir)) {
            assertEquals(0, files.filter(Files::isRegularFile).count());
        }
        verify(songs, never()).save(any());
    }

    @Test
    void parsesAnMp3AndSavesItsDuration() throws Exception {
        when(genres.findById(1L)).thenReturn(Optional.of(Genre.builder().id(1L).build()));
        byte[] frames = new byte[417 * 100];
        for (int i = 0; i < frames.length; i += 417) {
            frames[i] = (byte) 0xff;
            frames[i + 1] = (byte) 0xfb;
            frames[i + 2] = (byte) 0x90;
            frames[i + 3] = 0x64;
        }
        var mp3 = new MockMultipartFile("audio", "track.mp3", "audio/mpeg", frames);
        service.publishAlbum("artist", albumRequest(1L), image(), List.of(mp3), List.of(image()));
        verify(songs).save(argThat(song -> song.getDuration().toSeconds() > 0));
    }

    @Test
    void rejectsMissingGenreAndOtherArtistsAlbums() throws Exception {
        assertThrows(ResponseStatusException.class, () -> service.publishAlbum("artist", albumRequest(null),
                image(), List.of(audio()), List.of(image())));
        Album other = Album.builder().id(2L).person(Person.builder().id(2L).build()).build();
        when(albums.findById(2L)).thenReturn(Optional.of(other));
        assertThrows(ResponseStatusException.class, () -> service.publishSong("artist", 2L,
                new PublicationService.Track("track", 1L), audio(), image()));
        assertThrows(ResponseStatusException.class, () -> service.publishSong("artist", null,
                new PublicationService.Track("track", 1L), audio(), image()));
        verify(songs, never()).save(any());
    }

    private PublicationService.AlbumRequest albumRequest(Long genreId) {
        return new PublicationService.AlbumRequest("album", List.of(new PublicationService.Track("track", genreId)));
    }

    private MockMultipartFile audio() {
        return new MockMultipartFile("audio", "track.mp3", "audio/mpeg", new byte[]{1, 2, 3});
    }

    private MockMultipartFile image() throws Exception {
        var bytes = new ByteArrayOutputStream();
        ImageIO.write(new BufferedImage(1, 1, BufferedImage.TYPE_INT_RGB), "png", bytes);
        return new MockMultipartFile("image", "cover.png", "image/png", bytes.toByteArray());
    }
}
