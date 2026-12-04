import { Injectable, computed, inject, signal } from '@angular/core';
import { Song } from '../models/song.model';
import { PersonService } from './person';
import { SongService } from './song';

@Injectable({
  providedIn: 'root'
})
export class LikesService {
  private personService = inject(PersonService);
  private songService = inject(SongService);

  liked = signal<Song[]>([]);
  likedIds = computed(() => new Set(this.liked().map((s) => s.id)));

  load(): void {
    this.personService.getLikes().subscribe({
      next: (songs) => this.liked.set(songs),
      error: () => this.liked.set([]),
    });
  }

  clear(): void {
    this.liked.set([]);
  }

  isLiked(song: Song): boolean {
    return this.likedIds().has(song.id);
  }

  toggle(song: Song): void {
    if (song.id === undefined) return;
    if (this.isLiked(song)) {
      this.songService.unlike(song.id).subscribe(() =>
        this.liked.update((list) => list.filter((s) => s.id !== song.id))
      );
    } else {
      this.songService.like(song.id).subscribe(() =>
        this.liked.update((list) => [...list, song])
      );
    }
  }
}
