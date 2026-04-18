import { Component, OnInit, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { MatTableModule } from '@angular/material/table';
import { MatButtonModule } from '@angular/material/button';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatSelectModule } from '@angular/material/select';
import { MatIconModule } from '@angular/material/icon';
import { VendasService, Venda } from '../vendas.service';

@Component({
  selector: 'app-vendas-list',
  standalone: true,
  imports: [CommonModule, FormsModule, MatTableModule, MatButtonModule,
            MatFormFieldModule, MatInputModule, MatSelectModule, MatIconModule],
  templateUrl: './vendas-list.component.html',
  styleUrls: ['./vendas-list.component.scss']
})
export class VendasListComponent implements OnInit {
  private service = inject(VendasService);

  vendas: Venda[] = [];
  filtroAtivo = 'RECENTES';
  busca = '';
  mes = new Date().getMonth() + 1;
  ano = new Date().getFullYear();
  colunas = ['data', 'numero', 'cliente', 'pagamento', 'faturado'];

  ngOnInit(): void { this.carregar(); }

  carregar(): void {
    const params: Record<string, string> = {};
    if (this.filtroAtivo === 'EM_ABERTO') params['status'] = 'ABERTA';
    if (this.filtroAtivo === 'CANCELADAS') params['status'] = 'CANCELADA';
    this.service.listar(params).subscribe(v => this.vendas = v);
  }

  setFiltro(f: string): void { this.filtroAtivo = f; this.carregar(); }

  get vendasFiltradas(): Venda[] {
    if (!this.busca.trim()) return this.vendas;
    const b = this.busca.toLowerCase();
    return this.vendas.filter(v =>
      (v.clienteNome ?? '').toLowerCase().includes(b) ||
      String(v.id).includes(b)
    );
  }

  meses = [1,2,3,4,5,6,7,8,9,10,11,12];
  anos = [2024, 2025, 2026];
}
