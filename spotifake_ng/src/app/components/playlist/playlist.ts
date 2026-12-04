import { Component, inject } from '@angular/core';
import { AuthService } from '../../services/auth';
import { LikesService } from '../../services/likes';
import { TrackList } from '../track-list/track-list';

@Component({
  imports: [TrackList],
  selector: 'app-playlist',
  templateUrl: './playlist.html',
})
export class Playlist {
  auth = inject(AuthService);
  likes = inject(LikesService);
}
