import { Component, OnInit, computed, inject, signal } from '@angular/core';
import { AuthService } from '../../services/auth';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { Album } from '../../models/album.model';
import { Person, Role } from '../../models/person.model';
import { AlbumService } from '../../services/album';
import { coverSrc, pfpSrc } from '../../utils';

@Component({
  imports: [RouterLink],
  selector: 'app-artist-detail',
  templateUrl: './artist-detail.html',
})
export class ArtistDetail implements OnInit {
  private route = inject(ActivatedRoute);
  private albumService = inject(AlbumService);
  private auth = inject(AuthService);

  artist = signal<Partial<Person> | null>(null);
  albums = signal<Album[]>([]);
  loading = signal(true);
  coverSrc = coverSrc;
  pfpSrc = pfpSrc;

  error = signal<string | null>(null);

  canDelete = computed(() => {
    const user = this.auth.user();
    return user?.role === Role.ADMIN || (!!user && user.id === this.artist()?.id);
  });

  deleteAlbum(album: Album): void {
    const password = prompt(`Per eliminare l'album "${album.name}" e i suoi brani inserisci la tua password:`);
    if (!password) return;
    this.albumService.deleteAlbum(album.id!, password).subscribe({
      next: () => {
        this.albums.update((list) => list.filter((a) => a.id !== album.id));
        this.error.set(null);
      },
      error: (err) =>
        this.error.set(
          err.status === 403
            ? 'Password non corretta o permessi insufficienti.'
            : `Impossibile eliminare l'album (${err.status}).`,
        ),
    });
  }

  ngOnInit(): void {
    const id = Number(this.route.snapshot.paramMap.get('id'));
    this.albumService.getAllAlbums().subscribe({
      next: (albums) => {
        const own = albums.filter((a) => a.person?.id === id);
        this.albums.set(own);
        this.artist.set(own[0]?.person ?? null);
        this.loading.set(false);
      },
      error: () => this.loading.set(false),
    });
  }
}
