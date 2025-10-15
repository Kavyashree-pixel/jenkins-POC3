import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Router, RouterModule } from '@angular/router';
import { EmployeesService } from '../services/employees.service';
import { AuthService } from '../services/auth.service';

type Emp = {
  id?: string | number;
  firstName?: string;
  lastName?: string;
  email?: string;
  phone?: string;
  departmentId?: string | number;
};

@Component({
  selector: 'app-employees',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterModule],
  templateUrl: './employees.component.html',
  styleUrls: ['./employees.component.css']
})
export class EmployeesComponent implements OnInit {
  // UI state
  loading = false;
  error = '';
  info = '';

  // data
  all: Emp[] = [];
  view: Emp[] = [];        // <- used by template
  q = '';                  // <- search text (template binds to this)

  // edit model
 m = { id: '', firstName: '', lastName: '', email: '', departmentId: '' };

  constructor(
    private api: EmployeesService,
    public auth: AuthService,
    private router: Router
  ) {}

  ngOnInit() { this.load(); }

  // ---------- load & search ----------
  load() {
    this.loading = true; this.error = '';
    this.api.list().subscribe({
      next: (rows: any[]) => {
        this.all = rows.map(r => ({
          id:           r.id ?? r._id ?? '',
          firstName:    r.firstName ?? r.fname ?? r.name ?? '',
          lastName:     r.lastName ?? r.lname ?? '',
          email:        r.email ?? '',
          phone:        r.phone ?? r.mobile ?? '',
          departmentId: r.departmentId ?? r.deptId ?? ''
        }));
        this.applyFilter();
        this.loading = false;
      },
      error: _ => { this.error = 'Failed to load employees'; this.loading = false; }
    });
  }

  applyFilter() {
    const s = this.q.trim().toLowerCase();
    if (!s) { this.view = [...this.all]; return; }
    this.view = this.all.filter(e =>
      String(e.id).toLowerCase().includes(s) ||
      (e.firstName||'').toLowerCase().includes(s) ||
      (e.lastName||'').toLowerCase().includes(s) ||
      (e.email||'').toLowerCase().includes(s) ||
      (e.phone||'').toLowerCase().includes(s) ||
      String(e.departmentId||'').toLowerCase().includes(s)
    );
  }

  // ---------- edit ----------
  edit(e: Emp)  { this.m = JSON.parse(JSON.stringify(e)); this.info = ''; this.error = ''; }
  clear()       { this.m = { id: '', firstName: '', lastName: '', email: '', departmentId: '' };
 this.info=''; this.error=''; }

  save(f: any) {
    if (f.invalid) return;
    if (!this.auth.hasAnyRole('ADMIN','HR')) return;
    this.info = ''; this.error = '';
    this.api.save(this.m).subscribe({
      next: _ => { this.info = 'Saved'; this.clear(); this.load(); },
      error: _ => { this.error = 'Save failed'; }
    });
  }

  remove(id: any) {
    if (!this.auth.hasAnyRole('ADMIN','HR')) return;
    if (!confirm('Delete this employee?')) return;
    this.api.delete(id).subscribe({
      next: _ => this.load(),
      error: _ => this.error = 'Delete failed'
    });
  }

  // ---------- logout used by template ----------
  logout() {
    this.auth.logout();
    this.router.navigate(['/login']);
  }
}




