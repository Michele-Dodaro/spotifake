import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { Album } from '../models/album.model';

@Injectable({
  providedIn: 'root'
})
export class AlbumService {
  private http = inject(HttpClient);
  private apiUrl = '/api/albums';

  getAllAlbums(): Observable<Album[]> {
    return this.http.get<Album[]>(this.apiUrl);
  }

  getAlbumByName(name: string): Observable<Album> {
    return this.http.get<Album>(`${this.apiUrl}/${name}`);
  }

  getAlbumsByPerson(username: string): Observable<Album[]> {
    return this.http.get<Album[]>(`${this.apiUrl}/person/${username}`);
  }

  getAlbumsByGenre(genreId: string): Observable<Album[]> {
    return this.http.get<Album[]>(`${this.apiUrl}/genre/${genreId}`);
  }

  createAlbum(form: FormData): Observable<Album> {
    return this.http.post<Album>(`${this.apiUrl}/new`, form);
  }

  deleteAlbum(id: number, password: string): Observable<void> {
    return this.http.delete<void>(`${this.apiUrl}/${id}`, { body: { password } });
  }
}