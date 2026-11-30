import { inject } from '@angular/core';
import { CanActivateFn } from '@angular/router';
import { KeycloakService } from 'keycloak-angular';

export const AuthGuard: CanActivateFn = async () => {
  return await inject(KeycloakService).isLoggedIn();
};

export const RoleGuard = (requiredRoles: string[]): CanActivateFn => () => {
  const kc = inject(KeycloakService);
  const userRoles = kc.getUserRoles(true);
  return requiredRoles.some(role => userRoles.includes(role));
};
