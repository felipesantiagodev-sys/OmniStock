import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

export interface MovimentoCaixa {
  id: number;
  caixaId: number;
  tipo: string;
  valor: number;
  data: string;
}

@Injectable({ providedIn: 'root' })
export class LivroCaixaService {
  private url = 'http://localhost:8080/api/livro-caixa';
  private http = inject(HttpClient);
  extrato(): Observable<MovimentoCaixa[]> { return this.http.get<MovimentoCaixa[]>(this.url); }
}
