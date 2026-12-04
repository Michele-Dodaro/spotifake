import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { LoginRequest, Person } from '../models/person.model';
import { Song } from '../models/song.model';

@Injectable({
  providedIn: 'root'
})
export class PersonService {
  private http = inject(HttpClient);
  private apiUrl = '/api/persons';

  login(credentials: LoginRequest): Observable<Person> {
    return this.http.post<Person>(`${this.apiUrl}/login`, credentials);
  }

  register(person: LoginRequest, file: File | null): Observable<Person> {
    const formData = new FormData();
    formData.append('person', new Blob([JSON.stringify(person)], { type: 'application/json' }));
    if (file) {
      formData.append('file', file);
    }
    return this.http.post<Person>(`${this.apiUrl}/registration`, formData);
  }

  changePassword(oldPassword: string, newPassword: string): Observable<void> {
    return this.http.put<void>(`${this.apiUrl}/me/password`, { oldPassword, newPassword });
  }

  resetPassword(username: string, newPassword: string): Observable<void> {
    return this.http.put<void>(`${this.apiUrl}/reset-password`, { username, newPassword });
  }

  updateProfile(username: string, file: File | null): Observable<Person> {
    const formData = new FormData();
    formData.append('username', username);
    if (file) {
      formData.append('file', file);
    }
    return this.http.put<Person>(`${this.apiUrl}/me/profile`, formData);
  }

  addListeningTime(seconds: number): Observable<Person> {
    return this.http.put<Person>(`${this.apiUrl}/me/listening`, { seconds });
  }

  becomeArtist(): Observable<Person> {
    return this.http.put<Person>(`${this.apiUrl}/me/artist`, null);
  }

  getLikes(): Observable<Song[]> {
    return this.http.get<Song[]>(`${this.apiUrl}/me/likes`);
  }

  deleteMe(password: string): Observable<void> {
    return this.http.delete<void>(`${this.apiUrl}/me`, { body: { password } });
  }
}
