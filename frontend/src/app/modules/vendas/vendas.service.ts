import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { ApiBaseService } from '../shared/api-base.service';
import { Observable } from 'rxjs';

export interface Venda {
  id: number;
  data: string;
  vendedorLogin: string;
  clienteNome: string;
  status: string;
  total: number;
  lucroBruto: number;
}

@Injectable({ providedIn: 'root' })
export class VendasService extends ApiBaseService<Venda> {
  constructor() { super('vendas'); }

  cancelar(id: number): Observable<Venda> {
    return this.http.put<Venda>(`${this.baseUrl}/vendas/${id}/cancelar`, {});
  }
}
