import { Injectable, computed, inject, signal } from '@angular/core';
import { Router } from '@angular/router';
import { Observable, tap } from 'rxjs';
import { Person } from '../models/person.model';
import { PersonService } from './person';

interface Session {
  user: Person;
  token: string;
}

const STORAGE_KEY = 'session';

@Injectable({
  providedIn: 'root'
})
export class AuthService {
  private personService = inject(PersonService);
  private router = inject(Router);
  private session = signal<Session | null>(this.restore());

  user = computed(() => this.session()?.user ?? null);
  token = computed(() => this.session()?.token ?? null);

  login(username: string, password: string): Observable<Person> {
    return this.personService.login({ username, password }).pipe(
      tap((user) => this.persist({ user, token: this.basicToken(username, password) }))
    );
  }

  updateUser(user: Person): void {
    const current = this.session();
    if (current) {
      this.persist({ ...current, user });
    }
  }

  // Il nickname fa parte del token Basic: va aggiornato dopo un cambio nome
  renameUser(user: Person): void {
    const current = this.session();
    if (!current) return;
    const decoded = new TextDecoder().decode(Uint8Array.from(atob(current.token), (c) => c.charCodeAt(0)));
    const password = decoded.slice(decoded.indexOf(':') + 1);
    this.persist({ user, token: this.basicToken(user.username, password) });
  }

  logout(): void {
    sessionStorage.removeItem(STORAGE_KEY);
    this.session.set(null);
    this.router.navigate(['/login']);
  }

  private persist(session: Session): void {
    sessionStorage.setItem(STORAGE_KEY, JSON.stringify(session));
    this.session.set(session);
  }

  private restore(): Session | null {
    try {
      return JSON.parse(sessionStorage.getItem(STORAGE_KEY) ?? 'null');
    } catch {
      return null;
    }
  }

  private basicToken(username: string, password: string): string {
    const bytes = new TextEncoder().encode(`${username}:${password}`);
    return btoa(String.fromCharCode(...bytes));
  }
}
