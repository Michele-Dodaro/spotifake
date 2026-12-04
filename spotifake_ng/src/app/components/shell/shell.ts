import { Component, OnInit, inject } from '@angular/core';
import { RouterLink, RouterLinkActive, RouterOutlet } from '@angular/router';
import { AuthService } from '../../services/auth';
import { LikesService } from '../../services/likes';
import { PlayerService } from '../../services/player';
import { formatSeconds, pfpSrc } from '../../utils';
import { Role } from '../../models/person.model';

@Component({
  imports: [RouterOutlet, RouterLink, RouterLinkActive],
  selector: 'app-shell',
  templateUrl: './shell.html',
})
export class Shell implements OnInit {
  auth = inject(AuthService);
  player = inject(PlayerService);
  likes = inject(LikesService);
  Role = Role;

  pfpSrc = pfpSrc;
  formatSeconds = formatSeconds;

  ngOnInit(): void {
    this.likes.load();
  }

  logout(): void {
    this.player.stop();
    this.likes.clear();
    this.auth.logout();
  }

  onSeek(event: Event): void {
    this.player.seek(Number((event.target as HTMLInputElement).value));
  }
}
