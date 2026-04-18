import { Component, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { Router } from '@angular/router';
import { MatIconModule } from '@angular/material/icon';
import { AuthService } from '../../core/services/auth.service';

interface Modulo {
  label: string;
  icon: string;
  rota: string;
  adminOnly?: boolean;
}

@Component({
  selector: 'app-home',
  standalone: true,
  imports: [CommonModule, MatIconModule],
  templateUrl: './home.component.html',
  styleUrls: ['./home.component.scss']
})
export class HomeComponent {
  private router = inject(Router);
  private auth = inject(AuthService);

  modulos: Modulo[] = [
    { label: 'Resumo',      icon: 'checklist',       rota: '/resumo' },
    { label: 'Editar loja', icon: 'storefront',       rota: '/minha-loja', adminOnly: true },
    { label: 'Pagamentos',  icon: 'payments',         rota: '/pagamentos' },
    { label: 'Produtos++',  icon: 'shopping_cart',    rota: '/produtos' },
    { label: 'Clientes',    icon: 'group',            rota: '/clientes' },
    { label: 'Vendas',      icon: 'sell',             rota: '/vendas' },
    { label: 'Estoque',     icon: 'inventory_2',      rota: '/estoque' },
    { label: 'Caixa',       icon: 'point_of_sale',    rota: '/caixa' },
    { label: 'Financeiro',  icon: 'trending_up',      rota: '/financeiro', adminOnly: true },
    { label: 'Livro Caixa', icon: 'menu_book',        rota: '/livro-caixa' }
  ];

  get modulosVisiveis(): Modulo[] {
    return this.modulos.filter(m => !m.adminOnly || this.auth.isAdmin());
  }

  navegar(rota: string): void {
    this.router.navigate([rota]);
  }
}
