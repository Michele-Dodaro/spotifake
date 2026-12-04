package org.app.spotifake_java.Controller;

import org.app.spotifake_java.config.SecurityConfig;
import org.app.spotifake_java.entity.Album;
import org.app.spotifake_java.repository.PersonRepository;
import org.app.spotifake_java.service.AlbumService;
import org.app.spotifake_java.service.GenreService;
import org.app.spotifake_java.service.PersonService;
import org.app.spotifake_java.service.PublicationService;
import org.app.spotifake_java.service.SongService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.mock.web.MockMultipartFile;

import java.nio.charset.StandardCharsets;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest({AlbumController.class, SongController.class})
@Import(SecurityConfig.class)
class PublicationSecurityTest {
    @Autowired MockMvc mvc;
    @MockitoBean AlbumService albumService;
    @MockitoBean SongService songService;
    @MockitoBean PersonService personService;
    @MockitoBean GenreService genreService;
    @MockitoBean PublicationService publicationService;
    @MockitoBean PersonRepository personRepository;

    @Test
    void onlyArtistsCanReachPublicationEndpoints() throws Exception {
        for (String endpoint : new String[]{"/api/albums/new", "/api/songs/new"}) {
            mvc.perform(multipart(endpoint)).andExpect(status().isUnauthorized());
            mvc.perform(multipart(endpoint).with(user("user").roles("USER"))).andExpect(status().isForbidden());
            mvc.perform(multipart(endpoint).with(user("admin").roles("ADMIN"))).andExpect(status().isForbidden());
            mvc.perform(multipart(endpoint).with(user("artist").roles("ARTIST"))).andExpect(status().isBadRequest());
        }
    }

    @Test
    void acceptsMultipartAlbumWithMultipleTracks() throws Exception {
        var metadata = new MockMultipartFile("album", "", "application/json",
                ("{\"name\":\"Album\",\"tracks\":[{\"name\":\"First\",\"genreId\":1},"
                        + "{\"name\":\"Second\",\"genreId\":2}]}").getBytes(StandardCharsets.UTF_8));
        var cover = new MockMultipartFile("cover", "cover.png", "image/png", new byte[]{1});
        var audio1 = new MockMultipartFile("audio", "one.mp3", "audio/mpeg", new byte[]{1});
        var audio2 = new MockMultipartFile("audio", "two.mp3", "audio/mpeg", new byte[]{2});
        var image1 = new MockMultipartFile("images", "one.png", "image/png", new byte[]{1});
        var image2 = new MockMultipartFile("images", "two.png", "image/png", new byte[]{2});
        when(publicationService.publishAlbum(eq("artist"), any(), any(), anyList(), anyList()))
                .thenReturn(Album.builder().name("Album").build());

        mvc.perform(multipart("/api/albums/new").file(metadata).file(cover)
                        .file(audio1).file(audio2).file(image1).file(image2)
                        .with(user("artist").roles("ARTIST")))
                .andExpect(status().isOk());
        verify(publicationService).publishAlbum(eq("artist"),
                argThat(album -> album.tracks().size() == 2 && album.tracks().get(1).genreId() == 2),
                any(), argThat(files -> files.size() == 2), argThat(files -> files.size() == 2));
    }
}
