import { Component, OnInit, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { MatTableModule } from '@angular/material/table';
import { LivroCaixaService, MovimentoCaixa } from '../livro-caixa.service';

@Component({
  selector: 'app-livro-caixa',
  standalone: true,
  imports: [CommonModule, MatTableModule],
  templateUrl: './livro-caixa.component.html',
  styleUrls: ['./livro-caixa.component.scss']
})
export class LivroCaixaComponent implements OnInit {
  private service = inject(LivroCaixaService);
  movimentos: MovimentoCaixa[] = [];
  colunas = ['data', 'caixaId', 'tipo', 'valor'];

  ngOnInit(): void { this.service.extrato().subscribe(m => this.movimentos = m); }
}
