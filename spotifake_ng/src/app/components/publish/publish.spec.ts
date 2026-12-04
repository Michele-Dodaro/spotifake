import { TestBed } from '@angular/core/testing';
import { Router } from '@angular/router';
import { of } from 'rxjs';
import { vi } from 'vitest';
import { AlbumService } from '../../services/album';
import { GenreService } from '../../services/genre';
import { Publish } from './publish';

describe('Publish', () => {
  const createAlbum = vi.fn();
  const navigate = vi.fn();

  beforeEach(() => {
    createAlbum.mockReset();
    navigate.mockReset();
    TestBed.configureTestingModule({
      imports: [Publish],
      providers: [
        { provide: AlbumService, useValue: { createAlbum } },
        { provide: GenreService, useValue: { getAllGenres: () => of([{ id: 1, name: 'Rock' }]) } },
        { provide: Router, useValue: { navigate } },
      ],
    });
  });

  it('requires an image, MP3 and genre for every track', () => {
    const component = TestBed.createComponent(Publish).componentInstance;
    component.name = 'Album';
    component.cover = new File(['cover'], 'cover.png', { type: 'image/png' });
    component.tracks[0].name = 'Track';
    component.tracks[0].audio = new File(['audio'], 'track.mp3', { type: 'audio/mpeg' });
    component.publish();
    expect(createAlbum).not.toHaveBeenCalled();
    expect(component.error()).toBeTruthy();
  });

  it('sends album metadata and matching files for each track', async () => {
    createAlbum.mockReturnValue(of({ name: 'Album' }));
    const component = TestBed.createComponent(Publish).componentInstance;
    component.name = ' Album ';
    component.cover = new File(['cover'], 'cover.png', { type: 'image/png' });
    component.tracks[0] = {
      name: 'Track', genreId: 1,
      audio: new File(['audio'], 'track.mp3', { type: 'audio/mpeg' }),
      image: new File(['image'], 'track.png', { type: 'image/png' }),
    };
    component.publish();

    const form: FormData = createAlbum.mock.calls[0][0];
    expect(JSON.parse(await (form.get('album') as Blob).text())).toEqual({
      name: 'Album', tracks: [{ name: 'Track', genreId: 1 }],
    });
    expect(form.getAll('audio')).toHaveLength(1);
    expect(form.getAll('images')).toHaveLength(1);
    expect(form.get('cover')).toBe(component.cover);
    expect(navigate).toHaveBeenCalledWith(['/home']);
  });
});
