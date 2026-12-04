import { HttpErrorResponse } from '@angular/common/http';
import { Component, OnInit, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { Genre } from '../../models/genre.model';
import { AlbumService } from '../../services/album';
import { GenreService } from '../../services/genre';

interface TrackDraft {
  name: string;
  genreId: number | null;
  audio: File | null;
  image: File | null;
}

@Component({
  imports: [FormsModule],
  selector: 'app-publish',
  templateUrl: './publish.html',
})
export class Publish implements OnInit {
  private albums = inject(AlbumService);
  private genreService = inject(GenreService);
  private router = inject(Router);

  genres = signal<Genre[]>([]);
  error = signal<string | null>(null);
  saving = signal(false);
  name = '';
  cover: File | null = null;
  tracks: TrackDraft[] = [this.newTrack()];

  ngOnInit(): void {
    this.genreService.getAllGenres().subscribe({
      next: genres => this.genres.set(genres),
      error: () => this.error.set('Impossibile caricare i generi. Ricarica la pagina.'),
    });
  }

  addTrack(): void {
    this.tracks.push(this.newTrack());
  }

  removeTrack(index: number): void {
    if (this.tracks.length > 1) this.tracks.splice(index, 1);
  }

  selectCover(event: Event): void {
    this.cover = (event.target as HTMLInputElement).files?.item(0) ?? null;
  }

  selectTrackFile(event: Event, track: TrackDraft, field: 'audio' | 'image'): void {
    track[field] = (event.target as HTMLInputElement).files?.item(0) ?? null;
  }

  publish(): void {
    if (this.saving()) return;
    if (!this.name.trim() || !this.cover || this.tracks.some(track =>
      !track.name.trim() || !track.genreId || !track.audio || !track.image
      || !track.audio.name.toLowerCase().endsWith('.mp3'))) {
      this.error.set('Inserisci il titolo e tutte le immagini, e scegli un genere e un file MP3 per ogni brano.');
      return;
    }

    const form = new FormData();
    form.append('album', new Blob([JSON.stringify({
      name: this.name.trim(),
      tracks: this.tracks.map(track => ({ name: track.name.trim(), genreId: track.genreId })),
    })], { type: 'application/json' }));
    form.append('cover', this.cover);
    for (const track of this.tracks) {
      if (track.audio && track.image) {
        form.append('audio', track.audio);
        form.append('images', track.image);
      }
    }
    this.error.set(null);
    this.saving.set(true);
    this.albums.createAlbum(form).subscribe({
      next: () => this.router.navigate(['/home']),
      error: (err: HttpErrorResponse) => {
        this.saving.set(false);
        this.error.set(err.status === 403
          ? 'Solo un artista può pubblicare.'
          : err.status === 413
            ? 'File troppo grandi: massimo 100 MB per file e 500 MB per album.'
          : err.status === 400
            ? 'Dati o file non validi: controlla immagini, MP3 e generi.'
            : 'Pubblicazione non riuscita. Riprova.');
      },
    });
  }

  private newTrack(): TrackDraft {
    return { name: '', genreId: null, audio: null, image: null };
  }
}
