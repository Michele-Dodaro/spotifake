import { Injectable, inject, signal } from '@angular/core';
import { Song } from '../models/song.model';
import { AuthService } from './auth';
import { PersonService } from './person';
import { SongService } from './song';

@Injectable({
  providedIn: 'root'
})
export class PlayerService {
  private songService = inject(SongService);
  private personService = inject(PersonService);
  private auth = inject(AuthService);
  private lastTick = 0;
  private flushing = false;
  private audio = new Audio();
  private queue: Song[] = [];
  private playAttempt = 0;

  current = signal<Song | null>(null);
  playing = signal(false);
  position = signal(0);
  length = signal(0);
  error = signal<string | null>(null);
  pendingSeconds = signal(0);

  constructor() {
    this.audio.addEventListener('timeupdate', () => {
      this.position.set(this.audio.currentTime);
      this.trackListening();
    });
    this.audio.addEventListener('loadedmetadata', () =>
      this.length.set(Number.isFinite(this.audio.duration) ? this.audio.duration : 0));
    this.audio.addEventListener('play', () => this.playing.set(true));
    this.audio.addEventListener('pause', () => {
      this.playing.set(false);
      this.lastTick = 0;
      this.flushListening();
    });
    this.audio.addEventListener('ended', () => {
      this.playing.set(false);
      this.next();
    });
    this.audio.addEventListener('error', () => {
      if (this.current()) {
        this.playing.set(false);
        this.error.set('Impossibile riprodurre questo brano: il file audio non è disponibile o non è valido.');
      }
    });
  }

  play(song: Song, queue: Song[] = [song]): void {
    if (song.id === undefined) {
      this.error.set('Impossibile riprodurre il brano: identificativo mancante.');
      return;
    }
    if (this.isPlaceholder(song)) {
      this.stop();
      this.queue = queue;
      this.current.set(song);
      this.error.set('Questo brano di esempio non contiene un file audio. Carica un MP3 per ascoltare musica.');
      return;
    }
    if (this.current()?.id === song.id) {
      this.queue = queue;
      this.toggle();
      return;
    }
    this.playAttempt++;
    this.audio.pause();
    this.queue = queue;
    this.current.set(song);
    this.position.set(0);
    this.length.set(0);
    this.error.set(null);
    this.audio.src = this.songService.getStreamUrl(song.id);
    this.startPlayback();
  }

  toggle(): void {
    const song = this.current();
    if (!song) return;
    if (this.isPlaceholder(song)) {
      this.error.set('Questo brano di esempio non contiene un file audio. Carica un MP3 per ascoltare musica.');
      return;
    }
    if (this.audio.paused) {
      this.error.set(null);
      this.startPlayback();
    } else {
      this.playAttempt++;
      this.audio.pause();
    }
  }

  next(): void {
    this.step(1);
  }

  previous(): void {
    this.step(-1);
  }

  seek(seconds: number): void {
    if (Number.isFinite(seconds) && this.length() > 0) {
      this.audio.currentTime = Math.max(0, Math.min(seconds, this.length()));
    }
  }

  stop(): void {
    this.playAttempt++;
    this.audio.pause();
    this.audio.removeAttribute('src');
    this.current.set(null);
    this.position.set(0);
    this.length.set(0);
    this.error.set(null);
  }

  private startPlayback(): void {
    const attempt = ++this.playAttempt;
    this.audio.play().catch(() => {
      if (attempt === this.playAttempt) {
        this.playing.set(false);
        this.error.set('Impossibile riprodurre questo brano: verifica il file audio e riprova.');
      }
    });
  }

  // Conta solo il tempo realmente riprodotto, inviandolo al server a blocchi
  private trackListening(): void {
    const now = Date.now();
    if (this.lastTick && !this.audio.paused && this.auth.user()) {
      const delta = (now - this.lastTick) / 1000;
      if (delta > 0 && delta < 2) {
        this.pendingSeconds.update((v) => v + delta);
      }
    }
    this.lastTick = now;
    if (this.pendingSeconds() >= 15) {
      this.flushListening();
    }
  }

  private flushListening(): void {
    const seconds = Math.floor(this.pendingSeconds());
    if (this.flushing || seconds < 1 || !this.auth.user()) return;
    this.flushing = true;
    this.pendingSeconds.update((v) => v - seconds);
    this.personService.addListeningTime(seconds).subscribe({
      next: (person) => {
        this.flushing = false;
        this.auth.updateUser(person);
      },
      error: () => {
        this.flushing = false;
        this.pendingSeconds.update((v) => v + seconds);
      },
    });
  }

  private isPlaceholder(song: Song): boolean {
    return /^https?:\/\/example\.com\/audio\//i.test(song.songUrl ?? '');
  }

  private step(delta: number): void {
    const index = this.queue.findIndex((s) => s.id === this.current()?.id);
    const target = this.queue[index + delta];
    if (target) {
      this.play(target, this.queue);
    } else if (delta > 0) {
      this.audio.pause();
    }
  }
}
