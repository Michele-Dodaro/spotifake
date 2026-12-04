import { Component, inject, input } from '@angular/core';
import { RouterLink } from '@angular/router';
import { Song } from '../../models/song.model';
import { LikesService } from '../../services/likes';
import { PlayerService } from '../../services/player';
import { coverSrc, formatDuration } from '../../utils';

@Component({
  imports: [RouterLink],
  selector: 'app-track-list',
  templateUrl: './track-list.html',
})
export class TrackList {
  songs = input.required<Song[]>();
  emptyText = input('Nessun brano disponibile');
  showIndex = input(true);

  player = inject(PlayerService);
  likes = inject(LikesService);
  formatDuration = formatDuration;
  coverSrc = coverSrc;
}
