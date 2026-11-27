import { Component, OnInit, inject, signal } from '@angular/core';
import { AlbumService } from '../../services/album';
import { Album } from '../../models/album.model';
import { Person } from '../../models/person.model';

interface ArtistRank {
  username: string;
  albumCount: number;
}

@Component({
  selector: 'app-home',
  styleUrls: ['./home.css'],
  templateUrl: './home.html',
})
export class Home implements OnInit {
  private albumService = inject(AlbumService);

  topArtists = signal<ArtistRank[]>([]);
  randomAlbums = signal<Album[]>([]);
  errorMessage = signal<string | null>(null);

  ngOnInit(): void {
    this.albumService.getAllAlbums().subscribe({
      next: (albums) => {
        this.topArtists.set(this.computeTopArtists(albums));
        this.randomAlbums.set(this.getRandomAlbums(albums));
      },
      error: (err) => {
        console.error('Errore caricamento album:', err);
        this.errorMessage.set(
          err.status === 0
            ? 'Impossibile raggiungere il server (backend non attivo o CORS bloccato).'
            : `Errore del server (${err.status}).`
        );
      },
    });
  }

  private computeTopArtists(albums: Album[]): ArtistRank[] {
    const counts = new Map<string, number>();

    for (const album of albums) {
      const username = (album.person as Partial<Person> | undefined)?.username;
      if (!username) continue;
      counts.set(username, (counts.get(username) ?? 0) + 1);
    }

    return [...counts.entries()]
      .map(([username, albumCount]) => ({ username, albumCount }))
      .sort((a, b) => b.albumCount - a.albumCount);
  }

  private getRandomAlbums(albums: Album[], count = 6): Album[] {
    const shuffled = [...albums];
    for (let i = shuffled.length - 1; i > 0; i--) {
      const j = Math.floor(Math.random() * (i + 1));
      [shuffled[i], shuffled[j]] = [shuffled[j], shuffled[i]];
    }
    return shuffled.slice(0, count);
  }
}