import { Component, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router } from '@angular/router';
import { AuthService } from '../../services/auth';
import { PersonService } from '../../services/person';

@Component({
  imports: [ReactiveFormsModule],
  selector: 'app-login',
  templateUrl: './login.html',
})
export class Login {
  private fb = inject(FormBuilder);
  private auth = inject(AuthService);
  private personService = inject(PersonService);
  private router = inject(Router);

  mode = signal<'login' | 'register' | 'password'>('login');
  loading = signal(false);
  errorMessage = signal<string | null>(null);
  successMessage = signal<string | null>(null);
  pfpFile: File | null = null;

  form = this.fb.nonNullable.group({
    username: ['', [Validators.required]],
    password: ['', [Validators.required]],
    newPassword: [''],
  });

  setMode(mode: 'login' | 'register' | 'password'): void {
    this.mode.set(mode);
    this.errorMessage.set(null);
    this.successMessage.set(null);
    const { password, newPassword } = this.form.controls;
    password.setValidators(mode === 'password' ? [] : [Validators.required]);
    password.updateValueAndValidity();
    newPassword.setValidators(mode === 'password' ? [Validators.required, Validators.minLength(4)] : []);
    newPassword.reset('');
  }

  onFileChange(event: Event): void {
    this.pfpFile = (event.target as HTMLInputElement).files?.[0] ?? null;
  }

  onSubmit(): void {
    if (this.form.invalid || this.loading()) {
      this.form.markAllAsTouched();
      return;
    }

    const { username, password, newPassword } = this.form.getRawValue();
    this.loading.set(true);
    this.errorMessage.set(null);
    this.successMessage.set(null);

    if (this.mode() === 'password') {
      this.personService.resetPassword(username, newPassword).subscribe({
        next: () => {
          this.loading.set(false);
          this.setMode('login');
          this.form.reset();
          this.successMessage.set('Password aggiornata. Ora puoi accedere.');
        },
        error: (err) =>
          this.fail(err.status === 404 ? 'Username non trovato.' : 'Impossibile aggiornare la password.'),
      });
    } else if (this.mode() === 'register') {
      this.personService.register({ username, password }, this.pfpFile).subscribe({
        next: () => this.signIn(username, password),
        error: () => this.fail('Registrazione non riuscita: username già in uso o immagine non valida.'),
      });
    } else {
      this.signIn(username, password);
    }
  }

  private signIn(username: string, password: string): void {
    this.auth.login(username, password).subscribe({
      next: () => {
        this.loading.set(false);
        this.router.navigate(['/home']);
      },
      error: (err) =>
        this.fail(err.status === 401 ? 'Credenziali non valide. Riprova.' : 'Errore di connessione al server.'),
    });
  }

  private fail(message: string): void {
    this.loading.set(false);
    this.errorMessage.set(message);
  }
}
