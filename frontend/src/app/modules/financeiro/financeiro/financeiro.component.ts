import { Component, OnInit, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { MatCardModule } from '@angular/material/card';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatSelectModule } from '@angular/material/select';
import { FinanceiroService, FinanceiroResumo } from '../financeiro.service';

@Component({
  selector: 'app-financeiro',
  standalone: true,
  imports: [CommonModule, FormsModule, MatCardModule, MatFormFieldModule, MatSelectModule],
  templateUrl: './financeiro.component.html',
  styleUrls: ['./financeiro.component.scss']
})
export class FinanceiroComponent implements OnInit {
  private service = inject(FinanceiroService);
  resumo: FinanceiroResumo | null = null;
  mes = new Date().getMonth() + 1;
  ano = new Date().getFullYear();
  meses = [1,2,3,4,5,6,7,8,9,10,11,12];
  anos = [2024, 2025, 2026];

  ngOnInit(): void { this.carregar(); }
  carregar(): void { this.service.resumo(this.mes, this.ano).subscribe(r => this.resumo = r); }
}
