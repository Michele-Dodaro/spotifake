import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';
import { Role } from '../models/person.model';
import { AuthService } from './auth';

export const artistGuard: CanActivateFn = () =>
  inject(AuthService).user()?.role === Role.ARTIST || inject(Router).createUrlTree(['/home']);
