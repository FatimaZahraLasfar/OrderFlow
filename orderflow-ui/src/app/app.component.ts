import { Component, OnInit } from '@angular/core';
import { RouterOutlet, RouterLink, RouterLinkActive } from '@angular/router';
import { CommonModule } from '@angular/common';
import { MatToolbarModule } from '@angular/material/toolbar';
import { MatButtonModule } from '@angular/material/button';
import { MatSidenavModule } from '@angular/material/sidenav';
import { MatListModule } from '@angular/material/list';
import { MatIconModule } from '@angular/material/icon';
import { KeycloakService } from 'keycloak-angular';

@Component({
  selector: 'app-root',
  standalone: true,
  imports: [
    CommonModule,
    RouterOutlet,
    RouterLink,
    RouterLinkActive,
    MatToolbarModule,
    MatButtonModule,
    MatSidenavModule,
    MatListModule,
    MatIconModule
  ],
  templateUrl: './app.component.html',
  styleUrls: ['./app.component.css']
})
export class AppComponent implements OnInit {
  user = '';

  constructor(private kc: KeycloakService) {}

  async ngOnInit() {
    try {
      const profile = await this.kc.loadUserProfile();
      this.user = profile.username ?? 'User';
    } catch (e) {
      this.user = 'User';
    }
  }

  // This checks if the user has ANY of the roles passed in the array
  hasRole(roles: string[]): boolean {
    if (!this.kc.getUserRoles) return false;
    const userRoles = this.kc.getUserRoles(true);
    return userRoles.some(role => roles.includes(role));
  }

  logout() {
    this.kc.logout(window.location.origin);
  }
}
