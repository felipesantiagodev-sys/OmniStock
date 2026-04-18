import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

export interface Caixa {
  id: number;
  abertura: string;
  fechamento: string;
  operadorLogin: string;
  valorInicial: number;
  valorFinal: number;
}

@Injectable({ providedIn: 'root' })
export class CaixaService {
  private readonly url = 'http://localhost:8081/api/caixa';
  private http = inject(HttpClient);

  listar(): Observable<Caixa[]> { return this.http.get<Caixa[]>(this.url); }

  abrir(valorInicial: number, operadorLogin: string): Observable<Caixa> {
    return this.http.post<Caixa>(this.url, { valorInicial, operadorLogin });
  }

  fechar(id: number): Observable<Caixa> {
    return this.http.put<Caixa>(`${this.url}/${id}/fechar`, {});
  }
}
