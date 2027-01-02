import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';
import { AuthService } from './auth.service';
import { Role } from './models';

// Cosmetic protection of the screens (the real protection will come from Keycloak).
export const roleGuard = (...roles: Role[]): CanActivateFn => () => {
  const role = inject(AuthService).role();
  return role && roles.includes(role) ? true : inject(Router).createUrlTree(['/login']);
};