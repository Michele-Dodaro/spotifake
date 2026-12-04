import { Component, OnInit, computed, inject, signal } from '@angular/core';
import { DecimalPipe } from '@angular/common';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { forkJoin } from 'rxjs';
import { Album } from '../../models/album.model';
import { Song } from '../../models/song.model';
import { AlbumService } from '../../services/album';
import { LikesService } from '../../services/likes';
import { PlayerService } from '../../services/player';
import { SongService } from '../../services/song';
import { coverSrc, formatDuration, formatSeconds } from '../../utils';

@Component({
  imports: [RouterLink, DecimalPipe],
  selector: 'app-album-detail',
  templateUrl: './album-detail.html',
})
export class AlbumDetail implements OnInit {
  private route = inject(ActivatedRoute);
  private albumService = inject(AlbumService);
  private songService = inject(SongService);
  player = inject(PlayerService);
  likes = inject(LikesService);

  album = signal<Album | null>(null);
  songs = signal<Song[]>([]);
  loading = signal(true);
  coverSrc = coverSrc;
  formatDuration = formatDuration;

  genres = computed(() => [
    ...new Set(this.songs().map((s) => s.genre?.name).filter((n): n is string => !!n)),
  ]);
  totalDuration = computed(() =>
    formatSeconds(this.songs().reduce((sum, s) => sum + durationSeconds(s.duration), 0)),
  );

  ngOnInit(): void {
    const id = Number(this.route.snapshot.paramMap.get('id'));
    forkJoin([this.albumService.getAllAlbums(), this.songService.getAllSongs()]).subscribe({
      next: ([albums, songs]) => {
        this.album.set(albums.find((a) => a.id === id) ?? null);
        this.songs.set(songs.filter((s) => s.album?.id === id));
        this.loading.set(false);
      },
      error: () => this.loading.set(false),
    });
  }

  playAll(): void {
    const list = this.songs();
    if (list.length) this.player.play(list[0], list);
  }

  shuffle(): void {
    const list = [...this.songs()].sort(() => Math.random() - 0.5);
    if (list.length) this.player.play(list[0], list);
  }
}

function durationSeconds(value: string | number | undefined): number {
  if (typeof value === 'number') return value;
  const m = /^PT(?:(\d+)H)?(?:(\d+)M)?(?:(\d+(?:\.\d+)?)S)?$/.exec(value ?? '');
  return m ? Number(m[1] ?? 0) * 3600 + Number(m[2] ?? 0) * 60 + Number(m[3] ?? 0) : 0;
}
