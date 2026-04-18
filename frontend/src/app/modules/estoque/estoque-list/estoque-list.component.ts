import { Component, OnInit, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { MatTableModule } from '@angular/material/table';
import { EstoqueService, MovimentoEstoque } from '../estoque.service';

@Component({
  selector: 'app-estoque-list',
  standalone: true,
  imports: [CommonModule, MatTableModule],
  templateUrl: './estoque-list.component.html',
  styleUrls: ['./estoque-list.component.scss']
})
export class EstoqueListComponent implements OnInit {
  private service = inject(EstoqueService);
  movimentos: MovimentoEstoque[] = [];
  colunas = ['data', 'produto', 'tipo', 'quantidade'];

  ngOnInit(): void { this.service.listarMovimentos().subscribe(m => this.movimentos = m); }
}
