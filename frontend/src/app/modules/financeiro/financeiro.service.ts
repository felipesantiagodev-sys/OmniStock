import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

export interface FinanceiroResumo {
  totalFaturado: number;
  totalLucro: number;
  totalVendas: number;
  ticketMedio: number;
}

@Injectable({ providedIn: 'root' })
export class FinanceiroService {
  private url = 'http://localhost:8080/api/financeiro';
  private http = inject(HttpClient);
  resumo(mes: number, ano: number): Observable<FinanceiroResumo> {
    return this.http.get<FinanceiroResumo>(`${this.url}/resumo?mes=${mes}&ano=${ano}`);
  }
}
