import { Component, OnInit, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { MatTableModule } from '@angular/material/table';
import { PagamentosService, Pagamento } from '../pagamentos.service';

@Component({
  selector: 'app-pagamentos-list',
  standalone: true,
  imports: [CommonModule, MatTableModule],
  templateUrl: './pagamentos-list.component.html',
  styleUrls: ['./pagamentos-list.component.scss']
})
export class PagamentosListComponent implements OnInit {
  private service = inject(PagamentosService);
  pagamentos: Pagamento[] = [];
  colunas = ['vendaId', 'tipo', 'valor', 'parcelas'];

  ngOnInit(): void { this.service.listar().subscribe(p => this.pagamentos = p); }
}
