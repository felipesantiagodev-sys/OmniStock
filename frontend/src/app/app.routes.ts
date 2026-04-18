import { Routes } from '@angular/router';
import { authGuard } from './core/guards/auth.guard';
import { roleGuard } from './core/guards/role.guard';

export const routes: Routes = [
  {
    path: 'login',
    loadComponent: () => import('./modules/auth/login/login.component').then(m => m.LoginComponent)
  },
  {
    path: '',
    canActivate: [authGuard],
    children: [
      {
        path: 'home',
        loadComponent: () => import('./modules/home/home.component').then(m => m.HomeComponent)
      },
      {
        path: 'vendas',
        loadComponent: () => import('./modules/vendas/vendas-list/vendas-list.component').then(m => m.VendasListComponent)
      },
      {
        path: 'caixa',
        loadComponent: () => import('./modules/caixa/caixa-list/caixa-list.component').then(m => m.CaixaListComponent)
      },
      {
        path: 'produtos',
        loadComponent: () => import('./modules/produtos/produtos-list/produtos-list.component').then(m => m.ProdutosListComponent)
      },
      {
        path: 'clientes',
        loadComponent: () => import('./modules/clientes/clientes-list/clientes-list.component').then(m => m.ClientesListComponent)
      },
      {
        path: 'estoque',
        loadComponent: () => import('./modules/estoque/estoque-list/estoque-list.component').then(m => m.EstoqueListComponent)
      },
      {
        path: 'pagamentos',
        loadComponent: () => import('./modules/pagamentos/pagamentos-list/pagamentos-list.component').then(m => m.PagamentosListComponent)
      },
      {
        path: 'livro-caixa',
        loadComponent: () => import('./modules/livro-caixa/livro-caixa/livro-caixa.component').then(m => m.LivroCaixaComponent)
      },
      {
        path: 'financeiro',
        canActivate: [roleGuard],
        loadComponent: () => import('./modules/financeiro/financeiro/financeiro.component').then(m => m.FinanceiroComponent)
      },
      {
        path: 'minha-loja',
        canActivate: [roleGuard],
        loadComponent: () => import('./modules/loja/loja-form/loja-form.component').then(m => m.LojaFormComponent)
      },
      {
        path: '',
        redirectTo: 'home',
        pathMatch: 'full'
      }
    ]
  },
  { path: '**', redirectTo: 'login' }
];
