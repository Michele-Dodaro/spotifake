package org.app.spotifake_java.Controller;

import org.app.spotifake_java.entity.Song;
import org.app.spotifake_java.service.PersonService;
import org.app.spotifake_java.service.PublicationService;
import org.app.spotifake_java.service.SongService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.http.HttpHeaders;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class SongStreamTest {
    @TempDir Path uploadDir;
    SongService songs = mock(SongService.class);
    MockMvc mvc;

    @BeforeEach
    void setUp() {
        mvc = MockMvcBuilders.standaloneSetup(new SongController(songs, mock(PersonService.class),
                mock(PublicationService.class), uploadDir)).build();
    }

    @Test
    void streamsFileAndSupportsByteRanges() throws Exception {
        Files.write(uploadDir.resolve("track.mp3"), new byte[]{1, 2, 3, 4, 5, 6});
        when(songs.findById(1L)).thenReturn(Song.builder().songUrl("track.mp3").build());

        mvc.perform(get("/api/songs/1/stream"))
                .andExpect(status().isOk())
                .andExpect(content().contentType("audio/mpeg"))
                .andExpect(content().bytes(new byte[]{1, 2, 3, 4, 5, 6}));
        mvc.perform(get("/api/songs/1/stream").header(HttpHeaders.RANGE, "bytes=2-4"))
                .andExpect(status().isPartialContent())
                .andExpect(header().string(HttpHeaders.CONTENT_RANGE, "bytes 2-4/6"))
                .andExpect(content().bytes(new byte[]{3, 4, 5}));
    }

    @Test
    void missingPlaceholderAndUnsafePathsReturnNotFound() throws Exception {
        when(songs.findById(1L)).thenReturn(Song.builder().songUrl("missing.mp3").build());
        when(songs.findById(2L)).thenReturn(Song.builder().songUrl("https://example.com/audio/song.mp3").build());
        when(songs.findById(3L)).thenReturn(Song.builder().songUrl("../other.mp3").build());
        for (long id = 1; id <= 4; id++) {
            mvc.perform(get("/api/songs/{id}/stream", id)).andExpect(status().isNotFound());
        }
    }
}
