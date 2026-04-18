import { Component, OnInit, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { MatTableModule } from '@angular/material/table';
import { MatButtonModule } from '@angular/material/button';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatIconModule } from '@angular/material/icon';
import { CaixaService, Caixa } from '../caixa.service';

@Component({
  selector: 'app-caixa-list',
  standalone: true,
  imports: [CommonModule, FormsModule, MatTableModule, MatButtonModule,
            MatFormFieldModule, MatInputModule, MatIconModule],
  templateUrl: './caixa-list.component.html',
  styleUrls: ['./caixa-list.component.scss']
})
export class CaixaListComponent implements OnInit {
  private service = inject(CaixaService);

  caixas: Caixa[] = [];
  filtro = 'RECENTES';
  colunas = ['abertura', 'valorInicial', 'vendas', 'estorno', 'emCaixa'];

  ngOnInit(): void { this.service.listar().subscribe(c => this.caixas = c); }

  abrirCaixa(): void {
    this.service.abrir(0, '').subscribe(() => this.ngOnInit());
  }
}
