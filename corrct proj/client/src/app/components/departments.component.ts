import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { RouterModule } from '@angular/router';
import { DepartmentsService } from '../services/departments.service';
import { AuthService } from '../services/auth.service';

type Dept = { id?: string; name?: string; description?: string };

@Component({
  selector: 'app-departments',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterModule],
  templateUrl: './departments.component.html',
 styleUrls: ['./departments.component.css'] 
})
export class DepartmentsComponent implements OnInit {
  loading = false;
  error = '';
  info = '';

  all: Dept[] = [];
  view: Dept[] = [];
  q = '';

  m: Dept = { id: '', name: '', description: '' };

  constructor(private api: DepartmentsService, public auth: AuthService) {}

  ngOnInit() { this.load(); }

  load() {
    this.loading = true; this.error = '';
    this.api.list().subscribe({
      next: (rows: any[]) => {
        this.all = rows.map(r => ({
          id:          r.departmentId ?? r.id ?? r._id ?? '',
          name:        r.name ?? r.departmentName ?? '',
          description: r.description ?? r.desc ?? ''
        }));
        this.applyFilter();
        this.loading = false; 
      },
      error: _ => { this.error = 'Failed to load departments'; this.loading = false; }
    });
  }

  applyFilter() {
    const s = this.q.trim().toLowerCase();
    this.view = !s ? [...this.all] :
      this.all.filter(d =>
        String(d.id).toLowerCase().includes(s) ||
        (d.name||'').toLowerCase().includes(s) ||
        (d.description||'').toLowerCase().includes(s)
      );
  }

  edit(d: Dept) { this.m = JSON.parse(JSON.stringify(d)); this.info = ''; this.error = ''; }
  clear()       { this.m = { id:'', name:'', description:'' }; this.info=''; this.error=''; }

save(f: any) {
  if (f.invalid || !this.auth.hasAnyRole('ADMIN','HR')) return;
  this.info = ''; this.error = '';

  const payload = {
    departmentId: this.m.id || undefined,   // <-- crucial
    name: this.m.name,
    description: this.m.description
  };

  this.api.save(payload).subscribe({
    next: _ => { this.info = 'Saved'; this.clear(); this.load(); },
    error: _ => { this.error = 'Save failed'; }
  });
}

  remove(id: any) {
    if (!this.auth.hasAnyRole('ADMIN','HR')) return;
    if (!confirm('Delete this department?')) return;
    this.api.delete(id).subscribe({
      next: _ => this.load(),
      error: _ => this.error = 'Delete failed'
    });
  }
}
