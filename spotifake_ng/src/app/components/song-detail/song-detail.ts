import { Component, OnInit, computed, inject, signal } from '@angular/core';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { Song } from '../../models/song.model';
import { LikesService } from '../../services/likes';
import { PlayerService } from '../../services/player';
import { SongService } from '../../services/song';
import { coverSrc, formatDuration } from '../../utils';

@Component({
  imports: [RouterLink],
  selector: 'app-song-detail',
  templateUrl: './song-detail.html',
})
export class SongDetail implements OnInit {
  private route = inject(ActivatedRoute);
  private songService = inject(SongService);
  player = inject(PlayerService);
  likes = inject(LikesService);

  song = signal<Song | null>(null);
  allSongs = signal<Song[]>([]);
  loading = signal(true);
  coverSrc = coverSrc;
  formatDuration = formatDuration;

  albumSongs = computed(() => {
    const albumId = this.song()?.album?.id;
    return albumId ? this.allSongs().filter((s) => s.album?.id === albumId) : [];
  });

  ngOnInit(): void {
    const id = Number(this.route.snapshot.paramMap.get('id'));
    this.songService.getAllSongs().subscribe({
      next: (songs) => {
        this.allSongs.set(songs);
        this.song.set(songs.find((s) => s.id === id) ?? null);
        this.loading.set(false);
      },
      error: () => this.loading.set(false),
    });
  }
}
