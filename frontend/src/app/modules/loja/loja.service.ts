import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

export interface Loja {
  id: number;
  nome: string;
  cnpj: string;
  endereco: string;
  telefone: string;
}

@Injectable({ providedIn: 'root' })
export class LojaService {
  private url = 'http://localhost:8081/api/loja';
  private http = inject(HttpClient);
  buscar(): Observable<Loja> { return this.http.get<Loja>(this.url); }
  atualizar(loja: Partial<Loja>): Observable<Loja> { return this.http.put<Loja>(this.url, loja); }
}
