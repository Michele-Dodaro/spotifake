import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { Song } from '../models/song.model';

@Injectable({
  providedIn: 'root'
})
export class SongService {
  private http = inject(HttpClient);
  private apiUrl = '/api/songs';

  getAllSongs(): Observable<Song[]> {
    return this.http.get<Song[]>(this.apiUrl);
  }

  getStreamUrl(id: number): string {
    return `${this.apiUrl}/${id}/stream`;
  }

  like(id: number): Observable<void> {
    return this.http.post<void>(`${this.apiUrl}/${id}/like`, null);
  }

  unlike(id: number): Observable<void> {
    return this.http.delete<void>(`${this.apiUrl}/${id}/like`);
  }

  createSong(song: Song, file: File, image: File): Observable<Song> {
    const formData = new FormData();
    formData.append('song', new Blob([JSON.stringify(song)], { type: 'application/json' }));
    formData.append('file', file);
    formData.append('image', image);

    return this.http.post<Song>(`${this.apiUrl}/new`, formData);
  }

  deleteSong(id: number): Observable<void> {
    return this.http.delete<void>(`${this.apiUrl}/${id}/stream`);
  }
}
