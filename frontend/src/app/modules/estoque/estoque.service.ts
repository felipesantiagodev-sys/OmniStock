import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

export interface MovimentoEstoque {
  id: number;
  produtoNome: string;
  tipo: string;
  quantidade: number;
  data: string;
}

@Injectable({ providedIn: 'root' })
export class EstoqueService {
  private url = 'http://localhost:8081/api/estoque';
  private http = inject(HttpClient);
  listarMovimentos(): Observable<MovimentoEstoque[]> {
    return this.http.get<MovimentoEstoque[]>(`${this.url}/movimentos`);
  }
}
