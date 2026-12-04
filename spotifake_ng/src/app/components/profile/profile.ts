import { Component, OnInit, computed, inject, signal } from '@angular/core';
import { Album } from '../../models/album.model';
import { AlbumService } from '../../services/album';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { Role } from '../../models/person.model';
import { AuthService } from '../../services/auth';
import { PersonService } from '../../services/person';
import { PlayerService } from '../../services/player';
import { LikesService } from '../../services/likes';
import { coverSrc, formatListening, pfpSrc, timeToSeconds } from '../../utils';

@Component({
  imports: [ReactiveFormsModule],
  selector: 'app-profile',
  templateUrl: './profile.html',
})
export class Profile implements OnInit {
  private albumService = inject(AlbumService);
  myAlbums = signal<Album[]>([]);
  albumsError = signal<string | null>(null);
  coverSrc = coverSrc;

  ngOnInit(): void {
    const me = this.auth.user();
    if (me?.role !== Role.ARTIST && me?.role !== Role.ADMIN) return;
    this.albumService.getAllAlbums().subscribe({
      next: (all) => this.myAlbums.set(all.filter((a) => a.person?.id === me.id)),
      error: () => this.albumsError.set('Impossibile caricare i tuoi album.'),
    });
  }

  deleteAlbum(album: Album): void {
    const password = prompt(`Per eliminare l'album "${album.name}" e i suoi brani inserisci la tua password:`);
    if (!password) return;
    this.albumService.deleteAlbum(album.id!, password).subscribe({
      next: () => {
        this.myAlbums.update((list) => list.filter((a) => a.id !== album.id));
        this.albumsError.set(null);
      },
      error: (err) =>
        this.albumsError.set(
          err.status === 403
            ? 'Password non corretta o permessi insufficienti.'
            : `Impossibile eliminare l'album (${err.status}).`,
        ),
    });
  }
  private fb = inject(FormBuilder);
  private personService = inject(PersonService);
  private player = inject(PlayerService);
  private likes = inject(LikesService);
  auth = inject(AuthService);

  Role = Role;
  formatListening = formatListening;
  timeToSeconds = timeToSeconds;
  playerPending = () => this.player.pendingSeconds();

  profileMessage = signal<{ ok: boolean; text: string } | null>(null);
  newPfp: File | null = null;
  pfpPreview = signal<string | null>(null);
  saving = signal(false);
  profileForm = this.fb.nonNullable.group({
    username: [this.auth.user()?.username ?? '', [Validators.required, Validators.maxLength(30)]],
  });

  onPfpChange(event: Event): void {
    const file = (event.target as HTMLInputElement).files?.[0] ?? null;
    this.profileMessage.set(null);
    if (file && !/^image\/(png|jpeg|webp|gif)$/.test(file.type)) {
      this.profileMessage.set({ ok: false, text: 'Formato non valido: usa PNG, JPEG, WEBP o GIF.' });
      this.newPfp = null;
      this.pfpPreview.set(null);
      return;
    }
    this.newPfp = file;
    this.pfpPreview.set(file ? URL.createObjectURL(file) : null);
  }

  saveProfile(): void {
    if (this.profileForm.invalid || this.saving()) {
      this.profileForm.markAllAsTouched();
      return;
    }
    this.saving.set(true);
    this.personService.updateProfile(this.profileForm.getRawValue().username.trim(), this.newPfp).subscribe({
      next: (person) => {
        this.auth.renameUser(person);
        this.newPfp = null;
        this.pfpPreview.set(null);
        this.saving.set(false);
        this.profileMessage.set({ ok: true, text: 'Profilo aggiornato.' });
      },
      error: (err) => {
        this.saving.set(false);
        this.profileMessage.set({
          ok: false,
          text: err.status === 409 ? 'Nickname già in uso.' : 'Impossibile aggiornare il profilo.',
        });
      },
    });
  }
  pfpSrc = pfpSrc;
  price = '9,99';

  paying = signal(false);
  paymentMessage = signal<string | null>(null);
  passwordMessage = signal<{ ok: boolean; text: string } | null>(null);
  deleteMessage = signal<string | null>(null);

  paymentForm = this.fb.nonNullable.group({
    holder: ['', Validators.required],
    card: ['', [Validators.required, Validators.pattern(/^(\d{4}\s?){3}\d{4}$/)]],
    expiry: ['', [Validators.required, Validators.pattern(/^(0[1-9]|1[0-2])\/\d{2}$/)]],
    cvc: ['', [Validators.required, Validators.pattern(/^\d{3}$/)]],
  });

  passwordForm = this.fb.nonNullable.group({
    oldPassword: ['', Validators.required],
    newPassword: ['', [Validators.required, Validators.minLength(4)]],
  });

  deleteForm = this.fb.nonNullable.group({
    password: ['', Validators.required],
  });

  pay(): void {
    if (this.paymentForm.invalid || this.paying()) {
      this.paymentForm.markAllAsTouched();
      return;
    }
    this.paying.set(true);
    this.paymentMessage.set(null);

    // Pagamento simulato: nessun dato della carta viene inviato al server
    setTimeout(() => {
      this.personService.becomeArtist().subscribe({
        next: (person) => {
          this.auth.updateUser(person);
          this.paying.set(false);
          this.paymentForm.reset();
        },
        error: () => {
          this.paying.set(false);
          this.paymentMessage.set('Pagamento non riuscito. Riprova.');
        },
      });
    }, 1500);
  }

  changePassword(): void {
    if (this.passwordForm.invalid) {
      this.passwordForm.markAllAsTouched();
      return;
    }
    const { oldPassword, newPassword } = this.passwordForm.getRawValue();
    this.personService.changePassword(oldPassword, newPassword).subscribe({
      next: () => {
        // Il token Basic salvato non è più valido: serve un nuovo accesso
        this.passwordMessage.set({ ok: true, text: 'Password aggiornata. Effettua di nuovo l\'accesso.' });
        setTimeout(() => this.auth.logout(), 1500);
      },
      error: (err) =>
        this.passwordMessage.set({
          ok: false,
          text: err.status === 403 ? 'La password attuale non è corretta.' : 'Impossibile aggiornare la password.',
        }),
    });
  }

  deleteAccount(): void {
    if (this.deleteForm.invalid) {
      this.deleteForm.markAllAsTouched();
      return;
    }
    this.personService.deleteMe(this.deleteForm.getRawValue().password).subscribe({
      next: () => {
        this.player.stop();
        this.likes.clear();
        this.auth.logout();
      },
      error: (err) =>
        this.deleteMessage.set(
          err.status === 403
            ? 'Password non corretta.'
            : err.status === 409
              ? 'Impossibile eliminare l\'account: hai ancora album o brani collegati.'
              : 'Errore durante l\'eliminazione.'
        ),
    });
  }
}
