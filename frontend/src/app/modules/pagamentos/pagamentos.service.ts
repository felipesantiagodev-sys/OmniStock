import { Injectable } from '@angular/core';
import { ApiBaseService } from '../shared/api-base.service';

export interface Pagamento {
  id: number;
  vendaId: number;
  tipo: string;
  valor: number;
  parcelas: number;
}

@Injectable({ providedIn: 'root' })
export class PagamentosService extends ApiBaseService<Pagamento> {
  constructor() { super('pagamentos'); }
}
