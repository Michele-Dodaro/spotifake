import { Component, inject } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router } from '@angular/router';
import { PersonService } from '../../services/person';
import { LoginRequest } from '../../models/person.model';

@Component({
  imports: [ReactiveFormsModule],
  selector: 'app-login',
  styleUrl: './login.css',
  templateUrl: './login.html',
})
export class Login {
  private fb = inject(FormBuilder);
  private personService = inject(PersonService);
  private router = inject(Router);

  loading = false;
  errorMessage: string | null = null;

  loginForm = this.fb.nonNullable.group({
    username: ['', [Validators.required]],
    password: ['', [Validators.required]],
  });

  onSubmit(): void {
    if (this.loginForm.invalid || this.loading) {
      this.loginForm.markAllAsTouched();
      return;
    }

    const credentials: LoginRequest = this.loginForm.getRawValue();
    this.loading = true;
    this.errorMessage = null;

    this.personService.login(credentials).subscribe({
      next: (person) => {
        this.loading = false;
        localStorage.setItem('currentUser', JSON.stringify(person));
        this.router.navigate(['/home']);
      },
      error: (err) => {
        this.loading = false;
        this.errorMessage = err.status === 401
          ? 'Credenziali non valide. Riprova.'
          : 'Errore di connessione al server.';
      },
    });
  }
}
