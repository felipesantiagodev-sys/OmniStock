import { Injectable } from '@angular/core';
import { ApiBaseService } from '../shared/api-base.service';

export interface Cliente {
  id?: number;
  nome: string;
  cpf: string;
  telefone: string;
  email: string;
}

@Injectable({ providedIn: 'root' })
export class ClientesService extends ApiBaseService<Cliente> {
  constructor() { super('clientes'); }
}
