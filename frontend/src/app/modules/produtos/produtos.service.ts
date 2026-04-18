import { Injectable } from '@angular/core';
import { inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { ApiBaseService } from '../shared/api-base.service';

export interface Produto {
  id?: number;
  nome: string;
  codigo: string;
  precoCusto: number;
  precoVenda: number;
  estoqueAtual: number;
  estoqueMinimo: number;
}

@Injectable({ providedIn: 'root' })
export class ProdutosService extends ApiBaseService<Produto> {
  constructor() { super('produtos'); }
}
