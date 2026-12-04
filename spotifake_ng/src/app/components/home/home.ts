import { Component, OnInit, computed, inject, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { Album } from '../../models/album.model';
import { Genre } from '../../models/genre.model';
import { Person, Role } from '../../models/person.model';
import { AuthService } from '../../services/auth';
import { Song } from '../../models/song.model';
import { AlbumService } from '../../services/album';
import { GenreService } from '../../services/genre';
import { SongService } from '../../services/song';
import { coverSrc, pfpSrc } from '../../utils';
import { TrackList } from '../track-list/track-list';

@Component({
  imports: [TrackList, RouterLink],
  selector: 'app-home',
  templateUrl: './home.html',
})
export class Home implements OnInit {
  private albumService = inject(AlbumService);
  private songService = inject(SongService);
  private genreService = inject(GenreService);
  private auth = inject(AuthService);

  albums = signal<Album[]>([]);
  songs = signal<Song[]>([]);
  genres = signal<Genre[]>([]);
  selectedGenre = signal<number | null>(null);
  query = signal('');
  errorMessage = signal<string | null>(null);
  coverSrc = coverSrc;
  pfpSrc = pfpSrc;

  filteredSongs = computed(() => {
    const q = this.query().trim().toLowerCase();
    const genre = this.selectedGenre();
    return this.songs().filter(
      (s) =>
        (genre === null || s.genre?.id === genre) &&
        (!q || ` ${s.album?.name ?? ''} ${s.album?.person?.username ?? ''}`.toLowerCase().includes(q)),
    );
  });

  filteredAlbums = computed(() => {
    const genre = this.selectedGenre();
    if (genre === null) return this.albums();
    const ids = new Set(this.songs().filter((s) => s.genre?.id === genre).map((s) => s.album?.id));
    return this.albums().filter((a) => ids.has(a.id));
  });

  genreRows = computed(() => {
    const selected = this.selectedGenre();
    return this.genres()
      .filter((g) => selected === null || g.id === selected)
      .map((genre) => {
        const ids = new Set(this.songs().filter((s) => s.genre?.id === genre.id).map((s) => s.album?.id));
        return { genre, albums: this.albums().filter((a) => ids.has(a.id)) };
      })
      .filter((row) => row.albums.length > 0);
  });

  artists = computed(() => {
    const map = new Map<number, Partial<Person>>();
    for (const a of this.albums()) {
      if (a.person?.id !== undefined && !map.has(a.person.id)) map.set(a.person.id, a.person);
    }
    return [...map.values()];
  });

  isAdmin = computed(() => this.auth.user()?.role === Role.ADMIN);
  adminMode = signal<'add' | 'remove' | null>(null);
  adminError = signal<string | null>(null);

  toggleAdmin(mode: 'add' | 'remove'): void {
    this.adminError.set(null);
    this.adminMode.set(this.adminMode() === mode ? null : mode);
  }

  addGenre(input: HTMLInputElement): void {
    const name = input.value.trim();
    if (!name) return;
    this.genreService.createGenre({ name }).subscribe({
      next: (genre) => {
        this.genres.update((list) => [...list, genre]);
        input.value = '';
        this.adminError.set(null);
      },
      error: (err) => this.adminError.set(err.error?.message ?? err.error?.error ?? `Errore (${err.status}).`),
    });
  }

  removeGenreByName(input: HTMLInputElement): void {
    const name = input.value.trim().toLowerCase();
    const genre = this.genres().find((g) => g.name.toLowerCase() === name);
    if (!genre) {
      this.adminError.set('Seleziona un genere esistente dalla lista.');
      return;
    }
    this.removeGenre(genre);
    input.value = '';
  }

  removeGenre(genre: Genre): void {
    if (genre.id === undefined || !confirm(`Rimuovere il genere "${genre.name}"?`)) return;
    this.genreService.deleteGenre(genre.id).subscribe({
      next: () => {
        this.genres.update((list) => list.filter((g) => g.id !== genre.id));
        if (this.selectedGenre() === genre.id) this.selectedGenre.set(null);
        this.adminError.set(null);
      },
      error: (err) =>
        this.adminError.set(
          err.status === 409
            ? 'Il genere è usato da dei brani e non può essere rimosso.'
            : `Errore (${err.status}).`,
        ),
    });
  }

  scroll(track: HTMLElement, direction: number): void {
    track.scrollBy({ left: direction * track.clientWidth * 0.8, behavior: 'smooth' });
  }

  ngOnInit(): void {
    this.genreService.getAllGenres().subscribe({ next: (genres) => this.genres.set(genres) });
    this.albumService.getAllAlbums().subscribe({
      next: (albums) => this.albums.set(albums),
      error: (err) => this.errorMessage.set(this.describe(err.status)),
    });
    this.songService.getAllSongs().subscribe({
      next: (songs) => this.songs.set(songs),
      error: (err) => this.errorMessage.set(this.describe(err.status)),
    });
  }

  selectGenre(id: number | undefined): void {
    this.selectedGenre.set(id === undefined || id === this.selectedGenre() ? null : id);
  }

  onSearch(event: Event): void {
    this.query.set((event.target as HTMLInputElement).value);
  }

  private describe(status: number): string {
    return status === 0
      ? 'Impossibile raggiungere il server (backend non attivo).'
      : `Errore del server (${status}).`;
  }
}

