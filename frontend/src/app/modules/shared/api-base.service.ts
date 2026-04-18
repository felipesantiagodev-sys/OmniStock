import { inject } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';

export abstract class ApiBaseService<T> {
  protected readonly baseUrl = 'http://localhost:8081/api';
  protected http = inject(HttpClient);

  constructor(protected path: string) {}

  listar(params?: Record<string, string>): Observable<T[]> {
    let httpParams = new HttpParams();
    if (params) Object.keys(params).forEach(k => { httpParams = httpParams.set(k, params[k]); });
    return this.http.get<T[]>(`${this.baseUrl}/${this.path}`, { params: httpParams });
  }

  buscar(id: number): Observable<T> {
    return this.http.get<T>(`${this.baseUrl}/${this.path}/${id}`);
  }

  criar(body: Partial<T>): Observable<T> {
    return this.http.post<T>(`${this.baseUrl}/${this.path}`, body);
  }

  atualizar(id: number, body: Partial<T>): Observable<T> {
    return this.http.put<T>(`${this.baseUrl}/${this.path}/${id}`, body);
  }

  deletar(id: number): Observable<void> {
    return this.http.delete<void>(`${this.baseUrl}/${this.path}/${id}`);
  }
}
