import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable, tap } from 'rxjs';
import { Router } from '@angular/router';

@Injectable({ providedIn: 'root' })
export class AuthService {
  private base = '/api/auth';       // <-- relative, through proxy
  private KEY_TOKEN = 'token';
  private KEY_USER  = 'username';
  private KEY_ROLES = 'roles';

  constructor(private http: HttpClient, private router: Router) {}

  login(username: string, password: string): Observable<any> {
    return this.http.post<any>(`${this.base}/login`, { username, password }).pipe(
      tap(res => {
        localStorage.setItem(this.KEY_TOKEN, res.token);
        localStorage.setItem(this.KEY_USER,  res.username || username);
        localStorage.setItem(this.KEY_ROLES, JSON.stringify(res.roles || []));
      })
    );
  }

  forgot(username: string) {
    return this.http.post<any>(`${this.base}/forgot-password`, { username });
  }

  resetPassword(token: string, newPassword: string) {
    return this.http.post<any>(`${this.base}/reset-password`, { token, newPassword });
  }

  logout() {
    localStorage.removeItem(this.KEY_TOKEN);
    localStorage.removeItem(this.KEY_ROLES);
    localStorage.removeItem(this.KEY_USER);
    this.router.navigate(['/login']);            // <-- actually go to login
  }

  get token()       { return localStorage.getItem(this.KEY_TOKEN); }
  getUsername()     { return localStorage.getItem(this.KEY_USER) || ''; }  // <-- used in header
  get roles():string[] { try { return JSON.parse(localStorage.getItem(this.KEY_ROLES)||'[]'); } catch { return []; } }

  hasAnyRole(...need: string[]) {
    const have = new Set(this.roles.map(r => r.toUpperCase()));
    return need.some(n => have.has(n.toUpperCase()));
  }

  isLoggedIn() { return !!this.token; }
}
