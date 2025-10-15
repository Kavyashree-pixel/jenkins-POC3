import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule, NgForm } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { AuthService } from '../services/auth.service';

@Component({
  selector: 'app-forgot-password',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterLink],
  templateUrl: './forgot-password.component.html',
  styleUrls: ['./forgot-password.component.css']
})
export class ForgotPasswordComponent {

  // UI state
  step: 'request' | 'reset' = 'request';
  loading = false;
  msg = '';
  err = '';

  // request form
  username = '';

  // reset form
  token = '';
  newPassword = '';
  confirmPassword = '';

  constructor(private auth: AuthService) {}

  // ---------- Request token ----------
  sendToken(f: NgForm) {
    if (f.invalid) return;
    this.clearAlerts();
    this.loading = true;

    this.auth.forgot(this.username.trim()).subscribe({
      next: (res) => {
        // If your backend returns { token } for dev, we show it to help copy/paste
        const t = res?.token;
        this.msg = t
          ? `Reset link sent. Dev token: ${t}`
          : 'Reset link/token sent to your email.';
        // Move to reset step automatically if token is returned
        if (t) {
          this.step = 'reset';
          this.token = t;
        }
        this.loading = false;
      },
      error: (_) => {
        this.err = 'Unable to send reset token. Check the username.';
        this.loading = false;
      }
    });
  }

  // ---------- Reset password ----------
  resetPassword(f: NgForm) {
    if (f.invalid) return;
    this.clearAlerts();

    if (this.newPassword !== this.confirmPassword) {
      this.err = 'Passwords do not match.';
      return;
    }

    this.loading = true;
    this.auth.resetPassword(this.token.trim(), this.newPassword).subscribe({
      next: (_) => {
        this.msg = 'Password reset successful. You can sign in now.';
        this.loading = false;
        // Optionally keep step on reset or send back to request
        this.step = 'request';
        this.username = '';
        this.token = '';
        this.newPassword = '';
        this.confirmPassword = '';
      },
      error: (_) => {
        this.err = 'Reset failed. Token may be invalid or expired.';
        this.loading = false;
      }
    });
  }

  private clearAlerts() { this.msg = ''; this.err = ''; }
}
