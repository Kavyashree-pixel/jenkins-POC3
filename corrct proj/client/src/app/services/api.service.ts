import { Injectable, inject } from '@angular/core';
import { HttpClient, HttpHeaders, HttpParams } from '@angular/common/http';
import { environment } from '../../environments/environment';
import { Observable } from 'rxjs';
import { AuthService } from './auth.service';
import { EmployeeWithDept } from '../models/employee-with-dept';



export interface Employee {
  employeeId: string;
  firstName: string;
  lastName: string;
  email: string;
 
  departmentId?: string;
}

@Injectable({ providedIn: 'root' })
export class ApiService {
    

  private http = inject(HttpClient);
  private auth = inject(AuthService);
  private base = `${environment.apiUrl}/api`; // <- be sure your server is under /api

  private withAuth() {
    const t = this.auth.token;
    return t ? { headers: new HttpHeaders().set('Authorization', `Bearer ${t}`) } : {};
  }

    getEmployeesExpanded(q?: string): Observable<EmployeeWithDept[]> {
    let params = new HttpParams();
    if (q && q.trim()) params = params.set('q', q.trim());
    return this.http.get<EmployeeWithDept[]>('/api/employees/expanded', { params });
  }


  // Employees
  getEmployees(): Observable<Employee[]> {
    return this.http.get<Employee[]>(`${this.base}/employees`, this.withAuth());
  }
  searchEmployees(q: string): Observable<Employee[]> {
    return this.http.get<Employee[]>(`${this.base}/employees/search`, { ...this.withAuth(), params: { q } });
  }
  createEmployee(body: Employee) {
    return this.http.post(`${this.base}/employees`, body, this.withAuth());
  }
  updateEmployee(id: string, body: Employee) {
    return this.http.put(`${this.base}/employees/${encodeURIComponent(id)}`, body, this.withAuth());
  }
  deleteEmployee(id: string) {
    return this.http.delete(`${this.base}/employees/${encodeURIComponent(id)}`, this.withAuth());
  }

  // Departments
  getDepartments(): Observable<any[]> {
    return this.http.get<any[]>(`${this.base}/departments`, this.withAuth());
  }
  searchDepartments(q: string): Observable<any[]> {
    return this.http.get<any[]>(`${this.base}/departments/search`, { ...this.withAuth(), params: { q } });
  }
  createDepartment(body: any) {
    return this.http.post(`${this.base}/departments`, body, this.withAuth());
  }
  updateDepartment(id: string, body: any) {
    return this.http.put(`${this.base}/departments/${encodeURIComponent(id)}`, body, this.withAuth());
  }
  deleteDepartment(id: string) {
    return this.http.delete(`${this.base}/departments/${encodeURIComponent(id)}`, this.withAuth());
  }
}
