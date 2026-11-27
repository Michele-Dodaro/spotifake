import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { LoginRequest } from '../models/person.model';

@Injectable({
  providedIn: 'root'
})
export class PersonService {
  private apiUrl = 'http://localhost:8080/api/persons';

  constructor(private http: HttpClient) {}

  deletePerson(username: string): Observable<void> {
    return this.http.delete<void>(`${this.apiUrl}/${username}`);
  }

  login(credentials: LoginRequest): Observable<unknown> {
    return this.http.post(`${this.apiUrl}/login`, credentials);
  }
}
