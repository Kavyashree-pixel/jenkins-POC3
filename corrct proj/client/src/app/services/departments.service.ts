import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';

@Injectable({ providedIn: 'root' })
export class DepartmentsService {
  private base = '/api/departments'; // rely on Angular proxy to hit :9090
  constructor(private http: HttpClient) {}

  list()  { return this.http.get<any[]>(this.base); }
  save(d: any) { return this.http.post<any>(this.base, d); }       // upsert by id
  delete(id: string) { return this.http.delete<void>(`${this.base}/${id}`); }
}
