import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';

@Injectable({ providedIn: 'root' })
export class EmployeesService {
  private base = '/api/employees';   // <-- relative: goes through proxy
  constructor(private http: HttpClient) {}

  list() { return this.http.get<any[]>(this.base); }

  // backend saves via POST for both create & update (upsert pattern)
  save(emp: any) { return this.http.post<any>(this.base, emp); }

  delete(id: string) { return this.http.delete<void>(`${this.base}/${id}`); }
}
