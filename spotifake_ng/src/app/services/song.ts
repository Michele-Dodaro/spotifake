import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { Song } from '../models/song.model';

@Injectable({
  providedIn: 'root'
})
export class SongService {
  private http = inject(HttpClient);
  private apiUrl = 'http://localhost:8080/api/songs';

  getStreamUrl(id: string): string {
    return `${this.apiUrl}/${id}/stream`;
  }

  createSong(song: Song, file: File): Observable<Song> {
    const formData = new FormData();
    formData.append('song', new Blob([JSON.stringify(song)], { type: 'application/json' }));
    formData.append('file', file);

    return this.http.post<Song>(`${this.apiUrl}/new`, formData);
  }

  deleteSong(id: string): Observable<void> {
    return this.http.delete<void>(`${this.apiUrl}/${id}/stream`);
  }
}