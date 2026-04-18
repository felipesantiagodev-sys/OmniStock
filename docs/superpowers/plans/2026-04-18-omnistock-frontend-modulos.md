# OmniStock Frontend Módulos — Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Implementar todas as telas funcionais do OmniStock: Vendas, Caixa, Produtos, Clientes, Estoque, Financeiro, Pagamentos, Livro Caixa e Editar Loja.

**Architecture:** Cada módulo é um Angular lazy-loaded feature module com seu próprio serviço HTTP, componente de listagem e formulário modal. Todos os serviços consomem o backend REST em `http://localhost:8080/api/`.

**Tech Stack:** Angular 19, Angular Material (MatTable, MatDialog, MatPaginator, MatFormField), Reactive Forms.

**Pré-requisito:** Planos 1 e 2 concluídos. Backend rodando em porta 8080, frontend core funcionando.

---

## Mapa de Arquivos

```
frontend/src/app/modules/
├── shared/
│   └── api-base.service.ts
├── vendas/
│   ├── vendas.service.ts
│   ├── vendas-list/vendas-list.component.{ts,html,scss}
│   ├── vendas.module.ts
│   └── vendas.routes.ts
├── caixa/
│   ├── caixa.service.ts
│   ├── caixa-list/caixa-list.component.{ts,html,scss}
│   ├── caixa.module.ts
│   └── caixa.routes.ts
├── produtos/
│   ├── produtos.service.ts
│   ├── produtos-list/produtos-list.component.{ts,html,scss}
│   ├── produto-form/produto-form.component.{ts,html,scss}
│   ├── produtos.module.ts
│   └── produtos.routes.ts
├── clientes/
│   ├── clientes.service.ts
│   ├── clientes-list/clientes-list.component.{ts,html,scss}
│   ├── cliente-form/cliente-form.component.{ts,html,scss}
│   ├── clientes.module.ts
│   └── clientes.routes.ts
├── estoque/
│   ├── estoque.service.ts
│   ├── estoque-list/estoque-list.component.{ts,html,scss}
│   ├── estoque.module.ts
│   └── estoque.routes.ts
├── financeiro/
│   ├── financeiro.service.ts
│   ├── financeiro/financeiro.component.{ts,html,scss}
│   ├── financeiro.module.ts
│   └── financeiro.routes.ts
├── pagamentos/
│   ├── pagamentos.service.ts
│   ├── pagamentos-list/pagamentos-list.component.{ts,html,scss}
│   ├── pagamentos.module.ts
│   └── pagamentos.routes.ts
├── livro-caixa/
│   ├── livro-caixa.service.ts
│   ├── livro-caixa/livro-caixa.component.{ts,html,scss}
│   ├── livro-caixa.module.ts
│   └── livro-caixa.routes.ts
└── loja/
    ├── loja.service.ts
    ├── loja-form/loja-form.component.{ts,html,scss}
    ├── loja.module.ts
    └── loja.routes.ts
```

---

## Task 1: Serviços HTTP base e atualização das rotas

**Files:**
- Create: `frontend/src/app/modules/shared/api-base.service.ts`
- Modify: `frontend/src/app/app.routes.ts`

- [ ] **Step 1: Criar `api-base.service.ts`**

```typescript
// frontend/src/app/modules/shared/api-base.service.ts
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';

export abstract class ApiBaseService<T> {
  protected readonly baseUrl = 'http://localhost:8080/api';

  constructor(protected http: HttpClient, protected path: string) {}

  listar(params?: Record<string, string>): Observable<T[]> {
    let httpParams = new HttpParams();
    if (params) Object.keys(params).forEach(k => httpParams = httpParams.set(k, params[k]));
    return this.http.get<T[]>(`${this.baseUrl}/${this.path}`, { params: httpParams });
  }

  buscar(id: number): Observable<T> {
    return this.http.get<T>(`${this.baseUrl}/${this.path}/${id}`);
  }

  criar(body: Partial<T>): Observable<T> {
    return this.http.post<T>(`${this.baseUrl}/${this.path}`, body);
  }

  atualizar(id: number, body: Partial<T>): Observable<T> {
    return this.http.put<T>(`${this.baseUrl}/${this.path}/${id}`, body);
  }

  deletar(id: number): Observable<void> {
    return this.http.delete<void>(`${this.baseUrl}/${this.path}/${id}`);
  }
}
```

- [ ] **Step 2: Atualizar `app.routes.ts` com todas as rotas**

```typescript
// frontend/src/app/app.routes.ts
import { Routes } from '@angular/router';
import { AuthGuard } from './core/guards/auth.guard';
import { RoleGuard } from './core/guards/role.guard';

export const routes: Routes = [
  { path: 'login', loadChildren: () => import('./modules/auth/auth.module').then(m => m.AuthModule) },
  {
    path: '',
    canActivate: [AuthGuard],
    children: [
      { path: 'home', loadChildren: () => import('./modules/home/home.module').then(m => m.HomeModule) },
      { path: 'vendas', loadChildren: () => import('./modules/vendas/vendas.module').then(m => m.VendasModule) },
      { path: 'caixa', loadChildren: () => import('./modules/caixa/caixa.module').then(m => m.CaixaModule) },
      { path: 'produtos', loadChildren: () => import('./modules/produtos/produtos.module').then(m => m.ProdutosModule) },
      { path: 'clientes', loadChildren: () => import('./modules/clientes/clientes.module').then(m => m.ClientesModule) },
      { path: 'estoque', loadChildren: () => import('./modules/estoque/estoque.module').then(m => m.EstoqueModule) },
      { path: 'pagamentos', loadChildren: () => import('./modules/pagamentos/pagamentos.module').then(m => m.PagamentosModule) },
      { path: 'livro-caixa', loadChildren: () => import('./modules/livro-caixa/livro-caixa.module').then(m => m.LivroCaixaModule) },
      {
        path: 'financeiro',
        canActivate: [RoleGuard],
        loadChildren: () => import('./modules/financeiro/financeiro.module').then(m => m.FinanceiroModule)
      },
      {
        path: 'minha-loja',
        canActivate: [RoleGuard],
        loadChildren: () => import('./modules/loja/loja.module').then(m => m.LojaModule)
      },
    ]
  },
  { path: '', redirectTo: 'login', pathMatch: 'full' }
];
```

- [ ] **Step 3: Commit**

```bash
git add frontend/src/app/modules/shared/ frontend/src/app/app.routes.ts
git commit -m "feat: add shared ApiBaseService and complete app routes"
```

---

## Task 2: Módulo Vendas

**Files:**
- Create: `frontend/src/app/modules/vendas/vendas.service.ts`
- Create: `frontend/src/app/modules/vendas/vendas-list/vendas-list.component.ts`
- Create: `frontend/src/app/modules/vendas/vendas-list/vendas-list.component.html`
- Create: `frontend/src/app/modules/vendas/vendas-list/vendas-list.component.scss`
- Create: `frontend/src/app/modules/vendas/vendas.module.ts`
- Create: `frontend/src/app/modules/vendas/vendas.routes.ts`

- [ ] **Step 1: Criar `vendas.service.ts`**

```typescript
// frontend/src/app/modules/vendas/vendas.service.ts
import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { ApiBaseService } from '../shared/api-base.service';
import { Observable } from 'rxjs';

export interface Venda {
  id: number;
  data: string;
  vendedorLogin: string;
  clienteNome: string;
  status: string;
  total: number;
  lucroBruto: number;
}

@Injectable({ providedIn: 'root' })
export class VendasService extends ApiBaseService<Venda> {
  constructor(http: HttpClient) { super(http, 'vendas'); }

  cancelar(id: number): Observable<Venda> {
    return this.http.put<Venda>(`${this.baseUrl}/vendas/${id}/cancelar`, {});
  }
}
```

- [ ] **Step 2: Criar `vendas-list.component.ts`**

```typescript
// frontend/src/app/modules/vendas/vendas-list/vendas-list.component.ts
import { Component, OnInit } from '@angular/core';
import { VendasService, Venda } from '../vendas.service';

@Component({
  selector: 'app-vendas-list',
  templateUrl: './vendas-list.component.html',
  styleUrls: ['./vendas-list.component.scss']
})
export class VendasListComponent implements OnInit {
  vendas: Venda[] = [];
  filtroAtivo = 'RECENTES';
  busca = '';
  mes = new Date().getMonth() + 1;
  ano = new Date().getFullYear();
  colunas = ['data', 'numero', 'cliente', 'pagamento', 'faturado'];

  constructor(private service: VendasService) {}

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
}
```

- [ ] **Step 3: Criar `vendas-list.component.html`**

```html
<!-- frontend/src/app/modules/vendas/vendas-list/vendas-list.component.html -->
<div class="page-content">
  <div class="toolbar">
    <mat-form-field appearance="outline" class="busca">
      <mat-icon matPrefix>search</mat-icon>
      <input matInput [(ngModel)]="busca" placeholder="Busca" />
    </mat-form-field>

    <div class="filtros">
      <button mat-stroked-button [class.ativo]="filtroAtivo==='RECENTES'" (click)="setFiltro('RECENTES')">Recentes</button>
      <button mat-stroked-button [class.ativo]="filtroAtivo==='EM_ABERTO'" (click)="setFiltro('EM_ABERTO')">Em Aberto</button>
      <button mat-stroked-button [class.ativo]="filtroAtivo==='CANCELADAS'" (click)="setFiltro('CANCELADAS')">Canceladas</button>
    </div>

    <span class="spacer"></span>

    <mat-form-field appearance="outline" class="select-mes">
      <mat-select [(ngModel)]="mes" (ngModelChange)="carregar()">
        <mat-option *ngFor="let m of [1,2,3,4,5,6,7,8,9,10,11,12]" [value]="m">{{ m }}</mat-option>
      </mat-select>
      <mat-label>Mês</mat-label>
    </mat-form-field>

    <mat-form-field appearance="outline" class="select-ano">
      <mat-select [(ngModel)]="ano" (ngModelChange)="carregar()">
        <mat-option *ngFor="let a of [2024,2025,2026]" [value]="a">{{ a }}</mat-option>
      </mat-select>
      <mat-label>Ano</mat-label>
    </mat-form-field>
  </div>

  <table mat-table [dataSource]="vendasFiltradas" class="mat-elevation-z2">
    <ng-container matColumnDef="data">
      <th mat-header-cell *matHeaderCellDef>Data / Vendedor</th>
      <td mat-cell *matCellDef="let v">
        <div>{{ v.data | date:'dd/MM/yyyy HH:mm' }}</div>
        <div class="vendedor">{{ v.vendedorLogin }}</div>
      </td>
    </ng-container>
    <ng-container matColumnDef="numero">
      <th mat-header-cell *matHeaderCellDef>Número</th>
      <td mat-cell *matCellDef="let v">{{ v.id }}</td>
    </ng-container>
    <ng-container matColumnDef="cliente">
      <th mat-header-cell *matHeaderCellDef>Cliente</th>
      <td mat-cell *matCellDef="let v">{{ v.clienteNome }}</td>
    </ng-container>
    <ng-container matColumnDef="pagamento">
      <th mat-header-cell *matHeaderCellDef>Pagamento</th>
      <td mat-cell *matCellDef="let v">—</td>
    </ng-container>
    <ng-container matColumnDef="faturado">
      <th mat-header-cell *matHeaderCellDef>Faturado / Lucro</th>
      <td mat-cell *matCellDef="let v">
        <div>R$ {{ v.total | number:'1.2-2' }}</div>
        <div class="lucro">R$ {{ v.lucroBruto | number:'1.2-2' }}</div>
      </td>
    </ng-container>
    <tr mat-header-row *matHeaderRowDef="colunas"></tr>
    <tr mat-row *matRowDef="let row; columns: colunas;"></tr>
  </table>
</div>
```

- [ ] **Step 4: Criar `vendas-list.component.scss`**

```scss
.toolbar { display: flex; align-items: center; gap: 12px; margin-bottom: 16px; flex-wrap: wrap; }
.busca { width: 200px; }
.select-mes, .select-ano { width: 90px; }
.filtros button { margin-right: 4px; }
.filtros button.ativo { background: #e0e4ef; font-weight: 600; }
.spacer { flex: 1; }
.vendedor { color: #2e7d32; font-size: 0.85rem; }
.lucro { color: #2e7d32; font-size: 0.85rem; }
table { width: 100%; }
```

- [ ] **Step 5: Criar `vendas.routes.ts` e `vendas.module.ts`**

```typescript
// frontend/src/app/modules/vendas/vendas.routes.ts
import { NgModule } from '@angular/core';
import { RouterModule, Routes } from '@angular/router';
import { VendasListComponent } from './vendas-list/vendas-list.component';
const routes: Routes = [{ path: '', component: VendasListComponent }];
@NgModule({ imports: [RouterModule.forChild(routes)], exports: [RouterModule] })
export class VendasRoutingModule {}
```

```typescript
// frontend/src/app/modules/vendas/vendas.module.ts
import { NgModule } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { MatTableModule } from '@angular/material/table';
import { MatButtonModule } from '@angular/material/button';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatSelectModule } from '@angular/material/select';
import { MatIconModule } from '@angular/material/icon';
import { VendasListComponent } from './vendas-list/vendas-list.component';
import { VendasRoutingModule } from './vendas.routes';

@NgModule({
  declarations: [VendasListComponent],
  imports: [CommonModule, FormsModule, MatTableModule, MatButtonModule,
            MatFormFieldModule, MatInputModule, MatSelectModule, MatIconModule, VendasRoutingModule]
})
export class VendasModule {}
```

- [ ] **Step 6: Testar visualmente**

```bash
cd frontend && ng serve
```
Logar e navegar para `/vendas`. Expected: tabela com colunas e filtros visíveis.

- [ ] **Step 7: Commit**

```bash
git add frontend/src/app/modules/vendas/
git commit -m "feat: add vendas list screen with filters"
```

---

## Task 3: Módulo Caixa

**Files:**
- Create: `frontend/src/app/modules/caixa/caixa.service.ts`
- Create: `frontend/src/app/modules/caixa/caixa-list/caixa-list.component.{ts,html,scss}`
- Create: `frontend/src/app/modules/caixa/caixa.module.ts`
- Create: `frontend/src/app/modules/caixa/caixa.routes.ts`

- [ ] **Step 1: Criar `caixa.service.ts`**

```typescript
// frontend/src/app/modules/caixa/caixa.service.ts
import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

export interface Caixa {
  id: number;
  abertura: string;
  fechamento: string;
  operadorLogin: string;
  valorInicial: number;
  valorFinal: number;
}

@Injectable({ providedIn: 'root' })
export class CaixaService {
  private readonly url = 'http://localhost:8080/api/caixa';
  constructor(private http: HttpClient) {}

  listar(): Observable<Caixa[]> { return this.http.get<Caixa[]>(this.url); }

  abrir(valorInicial: number, operadorLogin: string): Observable<Caixa> {
    return this.http.post<Caixa>(this.url, { valorInicial, operadorLogin });
  }

  fechar(id: number): Observable<Caixa> {
    return this.http.put<Caixa>(`${this.url}/${id}/fechar`, {});
  }
}
```

- [ ] **Step 2: Criar `caixa-list.component.ts`**

```typescript
// frontend/src/app/modules/caixa/caixa-list/caixa-list.component.ts
import { Component, OnInit } from '@angular/core';
import { CaixaService, Caixa } from '../caixa.service';

@Component({
  selector: 'app-caixa-list',
  templateUrl: './caixa-list.component.html',
  styleUrls: ['./caixa-list.component.scss']
})
export class CaixaListComponent implements OnInit {
  caixas: Caixa[] = [];
  filtro = 'RECENTES';
  colunas = ['abertura', 'valorInicial', 'vendas', 'estorno', 'emCaixa'];

  constructor(private service: CaixaService) {}

  ngOnInit(): void { this.service.listar().subscribe(c => this.caixas = c); }

  abrirCaixa(): void {
    this.service.abrir(0, '').subscribe(() => this.ngOnInit());
  }
}
```

- [ ] **Step 3: Criar `caixa-list.component.html`**

```html
<!-- frontend/src/app/modules/caixa/caixa-list/caixa-list.component.html -->
<div class="page-content">
  <div class="toolbar">
    <mat-form-field appearance="outline" class="busca">
      <mat-icon matPrefix>search</mat-icon>
      <input matInput placeholder="Busca" />
    </mat-form-field>
    <button mat-stroked-button color="primary" (click)="abrirCaixa()">
      <mat-icon>point_of_sale</mat-icon> Pagamentos
    </button>
    <button mat-stroked-button color="accent" (click)="abrirCaixa()">
      <mat-icon>lock_open</mat-icon> Abri Caixa
    </button>
  </div>

  <div class="filtros" style="margin-bottom:12px;">
    <button mat-stroked-button [class.ativo]="filtro==='RECENTES'" (click)="filtro='RECENTES'">Recentes</button>
    <button mat-stroked-button [class.ativo]="filtro==='CANCELADAS'" (click)="filtro='CANCELADAS'">Canceladas</button>
  </div>

  <table mat-table [dataSource]="caixas" class="mat-elevation-z2">
    <ng-container matColumnDef="abertura">
      <th mat-header-cell *matHeaderCellDef>Abertura / Fechamento</th>
      <td mat-cell *matCellDef="let c">
        <div>{{ c.abertura | date:'dd/MM/yyyy HH:mm' }} {{ c.operadorLogin }}</div>
        <div class="fechamento">{{ c.fechamento | date:'dd/MM/yyyy HH:mm' }} {{ c.fechamento ? c.operadorLogin : '' }}</div>
      </td>
    </ng-container>
    <ng-container matColumnDef="valorInicial">
      <th mat-header-cell *matHeaderCellDef>Valor Inicial</th>
      <td mat-cell *matCellDef="let c">R$ {{ c.valorInicial | number:'1.2-2' }}</td>
    </ng-container>
    <ng-container matColumnDef="vendas">
      <th mat-header-cell *matHeaderCellDef>Vendas</th>
      <td mat-cell *matCellDef="let c">—</td>
    </ng-container>
    <ng-container matColumnDef="estorno">
      <th mat-header-cell *matHeaderCellDef>Estorno / Sangria</th>
      <td mat-cell *matCellDef="let c">—</td>
    </ng-container>
    <ng-container matColumnDef="emCaixa">
      <th mat-header-cell *matHeaderCellDef>Em Caixa</th>
      <td mat-cell *matCellDef="let c">R$ {{ (c.valorFinal ?? 0) | number:'1.2-2' }}</td>
    </ng-container>
    <tr mat-header-row *matHeaderRowDef="colunas"></tr>
    <tr mat-row *matRowDef="let row; columns: colunas;"></tr>
  </table>
</div>
```

- [ ] **Step 4: Criar `caixa-list.component.scss`**

```scss
.toolbar { display: flex; align-items: center; gap: 12px; margin-bottom: 16px; }
.busca { width: 200px; }
.filtros button { margin-right: 4px; }
.filtros button.ativo { background: #e0e4ef; font-weight: 600; }
.fechamento { color: #999; font-size: 0.85rem; }
table { width: 100%; }
```

- [ ] **Step 5: Criar módulo e rotas**

```typescript
// frontend/src/app/modules/caixa/caixa.routes.ts
import { NgModule } from '@angular/core';
import { RouterModule, Routes } from '@angular/router';
import { CaixaListComponent } from './caixa-list/caixa-list.component';
const routes: Routes = [{ path: '', component: CaixaListComponent }];
@NgModule({ imports: [RouterModule.forChild(routes)], exports: [RouterModule] })
export class CaixaRoutingModule {}
```

```typescript
// frontend/src/app/modules/caixa/caixa.module.ts
import { NgModule } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { MatTableModule } from '@angular/material/table';
import { MatButtonModule } from '@angular/material/button';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatIconModule } from '@angular/material/icon';
import { CaixaListComponent } from './caixa-list/caixa-list.component';
import { CaixaRoutingModule } from './caixa.routes';

@NgModule({
  declarations: [CaixaListComponent],
  imports: [CommonModule, FormsModule, MatTableModule, MatButtonModule,
            MatFormFieldModule, MatInputModule, MatIconModule, CaixaRoutingModule]
})
export class CaixaModule {}
```

- [ ] **Step 6: Commit**

```bash
git add frontend/src/app/modules/caixa/
git commit -m "feat: add caixa list screen"
```

---

## Task 4: Módulo Produtos (CRUD com Modal)

**Files:**
- Create: `frontend/src/app/modules/produtos/produtos.service.ts`
- Create: `frontend/src/app/modules/produtos/produtos-list/produtos-list.component.{ts,html,scss}`
- Create: `frontend/src/app/modules/produtos/produto-form/produto-form.component.{ts,html,scss}`
- Create: `frontend/src/app/modules/produtos/produtos.module.ts`
- Create: `frontend/src/app/modules/produtos/produtos.routes.ts`

- [ ] **Step 1: Criar `produtos.service.ts`**

```typescript
// frontend/src/app/modules/produtos/produtos.service.ts
import { Injectable } from '@angular/core';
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
  constructor(http: HttpClient) { super(http, 'produtos'); }
}
```

- [ ] **Step 2: Criar `produto-form.component.ts`**

```typescript
// frontend/src/app/modules/produtos/produto-form/produto-form.component.ts
import { Component, Inject } from '@angular/core';
import { FormBuilder, FormGroup, Validators } from '@angular/forms';
import { MatDialogRef, MAT_DIALOG_DATA } from '@angular/material/dialog';
import { Produto } from '../produtos.service';

@Component({
  selector: 'app-produto-form',
  templateUrl: './produto-form.component.html'
})
export class ProdutoFormComponent {
  form: FormGroup;

  constructor(
    private fb: FormBuilder,
    private dialogRef: MatDialogRef<ProdutoFormComponent>,
    @Inject(MAT_DIALOG_DATA) public data: Produto | null
  ) {
    this.form = this.fb.group({
      nome:         [data?.nome ?? '',    Validators.required],
      codigo:       [data?.codigo ?? ''],
      precoCusto:   [data?.precoCusto ?? 0, Validators.required],
      precoVenda:   [data?.precoVenda ?? 0, Validators.required],
      estoqueAtual: [data?.estoqueAtual ?? 0],
      estoqueMinimo:[data?.estoqueMinimo ?? 0]
    });
  }

  salvar(): void {
    if (this.form.invalid) return;
    this.dialogRef.close(this.form.value);
  }

  cancelar(): void { this.dialogRef.close(); }
}
```

- [ ] **Step 3: Criar `produto-form.component.html`**

```html
<!-- frontend/src/app/modules/produtos/produto-form/produto-form.component.html -->
<h2 mat-dialog-title>{{ data ? 'Editar Produto' : 'Novo Produto' }}</h2>
<mat-dialog-content>
  <form [formGroup]="form" class="form-grid">
    <mat-form-field appearance="outline">
      <mat-label>Nome *</mat-label>
      <input matInput formControlName="nome" />
    </mat-form-field>
    <mat-form-field appearance="outline">
      <mat-label>Código</mat-label>
      <input matInput formControlName="codigo" />
    </mat-form-field>
    <mat-form-field appearance="outline">
      <mat-label>Preço de Custo *</mat-label>
      <input matInput type="number" formControlName="precoCusto" />
    </mat-form-field>
    <mat-form-field appearance="outline">
      <mat-label>Preço de Venda *</mat-label>
      <input matInput type="number" formControlName="precoVenda" />
    </mat-form-field>
    <mat-form-field appearance="outline">
      <mat-label>Estoque Atual</mat-label>
      <input matInput type="number" formControlName="estoqueAtual" />
    </mat-form-field>
    <mat-form-field appearance="outline">
      <mat-label>Estoque Mínimo</mat-label>
      <input matInput type="number" formControlName="estoqueMinimo" />
    </mat-form-field>
  </form>
</mat-dialog-content>
<mat-dialog-actions align="end">
  <button mat-button (click)="cancelar()">Cancelar</button>
  <button mat-raised-button color="primary" (click)="salvar()">Salvar</button>
</mat-dialog-actions>
```

- [ ] **Step 4: Criar `produtos-list.component.ts`**

```typescript
// frontend/src/app/modules/produtos/produtos-list/produtos-list.component.ts
import { Component, OnInit } from '@angular/core';
import { MatDialog } from '@angular/material/dialog';
import { ProdutosService, Produto } from '../produtos.service';
import { ProdutoFormComponent } from '../produto-form/produto-form.component';

@Component({
  selector: 'app-produtos-list',
  templateUrl: './produtos-list.component.html',
  styleUrls: ['./produtos-list.component.scss']
})
export class ProdutosListComponent implements OnInit {
  produtos: Produto[] = [];
  colunas = ['nome', 'codigo', 'precoVenda', 'estoque', 'acoes'];

  constructor(private service: ProdutosService, private dialog: MatDialog) {}

  ngOnInit(): void { this.carregar(); }

  carregar(): void { this.service.listar().subscribe(p => this.produtos = p); }

  abrirForm(produto?: Produto): void {
    const ref = this.dialog.open(ProdutoFormComponent, {
      width: '480px',
      data: produto ?? null
    });
    ref.afterClosed().subscribe(result => {
      if (!result) return;
      if (produto?.id) {
        this.service.atualizar(produto.id, result).subscribe(() => this.carregar());
      } else {
        this.service.criar(result).subscribe(() => this.carregar());
      }
    });
  }

  deletar(id: number): void {
    if (confirm('Excluir produto?')) {
      this.service.deletar(id).subscribe(() => this.carregar());
    }
  }
}
```

- [ ] **Step 5: Criar `produtos-list.component.html`**

```html
<!-- frontend/src/app/modules/produtos/produtos-list/produtos-list.component.html -->
<div class="page-content">
  <div class="toolbar">
    <h2>Produtos</h2>
    <span class="spacer"></span>
    <button mat-raised-button color="primary" (click)="abrirForm()">
      <mat-icon>add</mat-icon> Novo Produto
    </button>
  </div>

  <table mat-table [dataSource]="produtos" class="mat-elevation-z2">
    <ng-container matColumnDef="nome">
      <th mat-header-cell *matHeaderCellDef>Nome</th>
      <td mat-cell *matCellDef="let p">{{ p.nome }}</td>
    </ng-container>
    <ng-container matColumnDef="codigo">
      <th mat-header-cell *matHeaderCellDef>Código</th>
      <td mat-cell *matCellDef="let p">{{ p.codigo }}</td>
    </ng-container>
    <ng-container matColumnDef="precoVenda">
      <th mat-header-cell *matHeaderCellDef>Preço Venda</th>
      <td mat-cell *matCellDef="let p">R$ {{ p.precoVenda | number:'1.2-2' }}</td>
    </ng-container>
    <ng-container matColumnDef="estoque">
      <th mat-header-cell *matHeaderCellDef>Estoque</th>
      <td mat-cell *matCellDef="let p">{{ p.estoqueAtual }}</td>
    </ng-container>
    <ng-container matColumnDef="acoes">
      <th mat-header-cell *matHeaderCellDef></th>
      <td mat-cell *matCellDef="let p">
        <button mat-icon-button (click)="abrirForm(p)"><mat-icon>edit</mat-icon></button>
        <button mat-icon-button color="warn" (click)="deletar(p.id!)"><mat-icon>delete</mat-icon></button>
      </td>
    </ng-container>
    <tr mat-header-row *matHeaderRowDef="colunas"></tr>
    <tr mat-row *matRowDef="let row; columns: colunas;"></tr>
  </table>
</div>
```

- [ ] **Step 6: Criar `produtos-list.component.scss`**

```scss
.toolbar { display: flex; align-items: center; margin-bottom: 16px; }
.spacer { flex: 1; }
table { width: 100%; }
```

- [ ] **Step 7: Criar rotas e módulo**

```typescript
// frontend/src/app/modules/produtos/produtos.routes.ts
import { NgModule } from '@angular/core';
import { RouterModule, Routes } from '@angular/router';
import { ProdutosListComponent } from './produtos-list/produtos-list.component';
const routes: Routes = [{ path: '', component: ProdutosListComponent }];
@NgModule({ imports: [RouterModule.forChild(routes)], exports: [RouterModule] })
export class ProdutosRoutingModule {}
```

```typescript
// frontend/src/app/modules/produtos/produtos.module.ts
import { NgModule } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ReactiveFormsModule } from '@angular/forms';
import { MatTableModule } from '@angular/material/table';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatDialogModule } from '@angular/material/dialog';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { ProdutosListComponent } from './produtos-list/produtos-list.component';
import { ProdutoFormComponent } from './produto-form/produto-form.component';
import { ProdutosRoutingModule } from './produtos.routes';

@NgModule({
  declarations: [ProdutosListComponent, ProdutoFormComponent],
  imports: [CommonModule, ReactiveFormsModule, MatTableModule, MatButtonModule,
            MatIconModule, MatDialogModule, MatFormFieldModule, MatInputModule, ProdutosRoutingModule]
})
export class ProdutosModule {}
```

- [ ] **Step 8: Testar CRUD**

```bash
cd frontend && ng serve
```
Navegar para `/produtos`. Criar produto, editar e deletar.
Expected: tabela atualiza sem recarregar a página.

- [ ] **Step 9: Commit**

```bash
git add frontend/src/app/modules/produtos/
git commit -m "feat: add produtos CRUD with modal form"
```

---

## Task 5: Módulo Clientes (CRUD com Modal)

**Files:** Seguir o mesmo padrão do módulo Produtos.

- [ ] **Step 1: Criar `clientes.service.ts`**

```typescript
// frontend/src/app/modules/clientes/clientes.service.ts
import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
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
  constructor(http: HttpClient) { super(http, 'clientes'); }
}
```

- [ ] **Step 2: Criar `cliente-form.component.ts`**

```typescript
// frontend/src/app/modules/clientes/cliente-form/cliente-form.component.ts
import { Component, Inject } from '@angular/core';
import { FormBuilder, FormGroup, Validators } from '@angular/forms';
import { MatDialogRef, MAT_DIALOG_DATA } from '@angular/material/dialog';
import { Cliente } from '../clientes.service';

@Component({
  selector: 'app-cliente-form',
  templateUrl: './cliente-form.component.html'
})
export class ClienteFormComponent {
  form: FormGroup;

  constructor(
    private fb: FormBuilder,
    private dialogRef: MatDialogRef<ClienteFormComponent>,
    @Inject(MAT_DIALOG_DATA) public data: Cliente | null
  ) {
    this.form = this.fb.group({
      nome:     [data?.nome ?? '',     Validators.required],
      cpf:      [data?.cpf ?? ''],
      telefone: [data?.telefone ?? ''],
      email:    [data?.email ?? '']
    });
  }

  salvar(): void {
    if (this.form.invalid) return;
    this.dialogRef.close(this.form.value);
  }

  cancelar(): void { this.dialogRef.close(); }
}
```

- [ ] **Step 3: Criar `cliente-form.component.html`**

```html
<!-- frontend/src/app/modules/clientes/cliente-form/cliente-form.component.html -->
<h2 mat-dialog-title>{{ data ? 'Editar Cliente' : 'Novo Cliente' }}</h2>
<mat-dialog-content>
  <form [formGroup]="form" class="form-grid">
    <mat-form-field appearance="outline">
      <mat-label>Nome *</mat-label>
      <input matInput formControlName="nome" />
    </mat-form-field>
    <mat-form-field appearance="outline">
      <mat-label>CPF</mat-label>
      <input matInput formControlName="cpf" />
    </mat-form-field>
    <mat-form-field appearance="outline">
      <mat-label>Telefone</mat-label>
      <input matInput formControlName="telefone" />
    </mat-form-field>
    <mat-form-field appearance="outline">
      <mat-label>Email</mat-label>
      <input matInput formControlName="email" />
    </mat-form-field>
  </form>
</mat-dialog-content>
<mat-dialog-actions align="end">
  <button mat-button (click)="cancelar()">Cancelar</button>
  <button mat-raised-button color="primary" (click)="salvar()">Salvar</button>
</mat-dialog-actions>
```

- [ ] **Step 4: Criar `clientes-list.component.ts`**

```typescript
// frontend/src/app/modules/clientes/clientes-list/clientes-list.component.ts
import { Component, OnInit } from '@angular/core';
import { MatDialog } from '@angular/material/dialog';
import { ClientesService, Cliente } from '../clientes.service';
import { ClienteFormComponent } from '../cliente-form/cliente-form.component';

@Component({
  selector: 'app-clientes-list',
  templateUrl: './clientes-list.component.html',
  styleUrls: ['./clientes-list.component.scss']
})
export class ClientesListComponent implements OnInit {
  clientes: Cliente[] = [];
  colunas = ['nome', 'cpf', 'telefone', 'email', 'acoes'];

  constructor(private service: ClientesService, private dialog: MatDialog) {}

  ngOnInit(): void { this.carregar(); }

  carregar(): void { this.service.listar().subscribe(c => this.clientes = c); }

  abrirForm(cliente?: Cliente): void {
    const ref = this.dialog.open(ClienteFormComponent, { width: '480px', data: cliente ?? null });
    ref.afterClosed().subscribe(result => {
      if (!result) return;
      if (cliente?.id) {
        this.service.atualizar(cliente.id, result).subscribe(() => this.carregar());
      } else {
        this.service.criar(result).subscribe(() => this.carregar());
      }
    });
  }

  deletar(id: number): void {
    if (confirm('Excluir cliente?')) {
      this.service.deletar(id).subscribe(() => this.carregar());
    }
  }
}
```

- [ ] **Step 5: Criar `clientes-list.component.html`**

```html
<!-- frontend/src/app/modules/clientes/clientes-list/clientes-list.component.html -->
<div class="page-content">
  <div class="toolbar">
    <h2>Clientes</h2>
    <span class="spacer"></span>
    <button mat-raised-button color="primary" (click)="abrirForm()">
      <mat-icon>add</mat-icon> Novo Cliente
    </button>
  </div>
  <table mat-table [dataSource]="clientes" class="mat-elevation-z2">
    <ng-container matColumnDef="nome">
      <th mat-header-cell *matHeaderCellDef>Nome</th>
      <td mat-cell *matCellDef="let c">{{ c.nome }}</td>
    </ng-container>
    <ng-container matColumnDef="cpf">
      <th mat-header-cell *matHeaderCellDef>CPF</th>
      <td mat-cell *matCellDef="let c">{{ c.cpf }}</td>
    </ng-container>
    <ng-container matColumnDef="telefone">
      <th mat-header-cell *matHeaderCellDef>Telefone</th>
      <td mat-cell *matCellDef="let c">{{ c.telefone }}</td>
    </ng-container>
    <ng-container matColumnDef="email">
      <th mat-header-cell *matHeaderCellDef>Email</th>
      <td mat-cell *matCellDef="let c">{{ c.email }}</td>
    </ng-container>
    <ng-container matColumnDef="acoes">
      <th mat-header-cell *matHeaderCellDef></th>
      <td mat-cell *matCellDef="let c">
        <button mat-icon-button (click)="abrirForm(c)"><mat-icon>edit</mat-icon></button>
        <button mat-icon-button color="warn" (click)="deletar(c.id!)"><mat-icon>delete</mat-icon></button>
      </td>
    </ng-container>
    <tr mat-header-row *matHeaderRowDef="colunas"></tr>
    <tr mat-row *matRowDef="let row; columns: colunas;"></tr>
  </table>
</div>
```

- [ ] **Step 6: Criar `clientes-list.component.scss`**

```scss
.toolbar { display: flex; align-items: center; margin-bottom: 16px; }
.spacer { flex: 1; }
table { width: 100%; }
```

- [ ] **Step 7: Criar rotas e módulo**

```typescript
// frontend/src/app/modules/clientes/clientes.routes.ts
import { NgModule } from '@angular/core';
import { RouterModule, Routes } from '@angular/router';
import { ClientesListComponent } from './clientes-list/clientes-list.component';
const routes: Routes = [{ path: '', component: ClientesListComponent }];
@NgModule({ imports: [RouterModule.forChild(routes)], exports: [RouterModule] })
export class ClientesRoutingModule {}
```

```typescript
// frontend/src/app/modules/clientes/clientes.module.ts
import { NgModule } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ReactiveFormsModule } from '@angular/forms';
import { MatTableModule } from '@angular/material/table';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatDialogModule } from '@angular/material/dialog';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { ClientesListComponent } from './clientes-list/clientes-list.component';
import { ClienteFormComponent } from './cliente-form/cliente-form.component';
import { ClientesRoutingModule } from './clientes.routes';

@NgModule({
  declarations: [ClientesListComponent, ClienteFormComponent],
  imports: [CommonModule, ReactiveFormsModule, MatTableModule, MatButtonModule,
            MatIconModule, MatDialogModule, MatFormFieldModule, MatInputModule, ClientesRoutingModule]
})
export class ClientesModule {}
```

- [ ] **Step 8: Commit**

```bash
git add frontend/src/app/modules/clientes/
git commit -m "feat: add clientes CRUD with modal form"
```

---

## Task 6: Módulos Estoque, Financeiro, Pagamentos, Livro Caixa e Loja

- [ ] **Step 1: Criar `estoque.service.ts` e `estoque-list` component**

```typescript
// frontend/src/app/modules/estoque/estoque.service.ts
import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

export interface MovimentoEstoque {
  id: number;
  produtoNome: string;
  tipo: string;
  quantidade: number;
  data: string;
}

@Injectable({ providedIn: 'root' })
export class EstoqueService {
  private url = 'http://localhost:8080/api/estoque';
  constructor(private http: HttpClient) {}
  listarMovimentos(): Observable<MovimentoEstoque[]> {
    return this.http.get<MovimentoEstoque[]>(`${this.url}/movimentos`);
  }
}
```

```typescript
// frontend/src/app/modules/estoque/estoque-list/estoque-list.component.ts
import { Component, OnInit } from '@angular/core';
import { EstoqueService, MovimentoEstoque } from '../estoque.service';

@Component({
  selector: 'app-estoque-list',
  templateUrl: './estoque-list.component.html',
  styleUrls: ['./estoque-list.component.scss']
})
export class EstoqueListComponent implements OnInit {
  movimentos: MovimentoEstoque[] = [];
  colunas = ['data', 'produto', 'tipo', 'quantidade'];

  constructor(private service: EstoqueService) {}
  ngOnInit(): void { this.service.listarMovimentos().subscribe(m => this.movimentos = m); }
}
```

```html
<!-- frontend/src/app/modules/estoque/estoque-list/estoque-list.component.html -->
<div class="page-content">
  <h2 style="margin-bottom:16px">Estoque</h2>
  <table mat-table [dataSource]="movimentos" class="mat-elevation-z2">
    <ng-container matColumnDef="data">
      <th mat-header-cell *matHeaderCellDef>Data</th>
      <td mat-cell *matCellDef="let m">{{ m.data | date:'dd/MM/yyyy HH:mm' }}</td>
    </ng-container>
    <ng-container matColumnDef="produto">
      <th mat-header-cell *matHeaderCellDef>Produto</th>
      <td mat-cell *matCellDef="let m">{{ m.produtoNome }}</td>
    </ng-container>
    <ng-container matColumnDef="tipo">
      <th mat-header-cell *matHeaderCellDef>Tipo</th>
      <td mat-cell *matCellDef="let m">
        <span [class]="m.tipo === 'ENTRADA' ? 'entrada' : 'saida'">{{ m.tipo }}</span>
      </td>
    </ng-container>
    <ng-container matColumnDef="quantidade">
      <th mat-header-cell *matHeaderCellDef>Quantidade</th>
      <td mat-cell *matCellDef="let m">{{ m.quantidade }}</td>
    </ng-container>
    <tr mat-header-row *matHeaderRowDef="colunas"></tr>
    <tr mat-row *matRowDef="let row; columns: colunas;"></tr>
  </table>
</div>
```

```scss
// frontend/src/app/modules/estoque/estoque-list/estoque-list.component.scss
table { width: 100%; }
.entrada { color: #2e7d32; font-weight: 600; }
.saida { color: #c62828; font-weight: 600; }
```

```typescript
// frontend/src/app/modules/estoque/estoque.routes.ts
import { NgModule } from '@angular/core';
import { RouterModule, Routes } from '@angular/router';
import { EstoqueListComponent } from './estoque-list/estoque-list.component';
const routes: Routes = [{ path: '', component: EstoqueListComponent }];
@NgModule({ imports: [RouterModule.forChild(routes)], exports: [RouterModule] })
export class EstoqueRoutingModule {}
```

```typescript
// frontend/src/app/modules/estoque/estoque.module.ts
import { NgModule } from '@angular/core';
import { CommonModule } from '@angular/common';
import { MatTableModule } from '@angular/material/table';
import { EstoqueListComponent } from './estoque-list/estoque-list.component';
import { EstoqueRoutingModule } from './estoque.routes';
@NgModule({
  declarations: [EstoqueListComponent],
  imports: [CommonModule, MatTableModule, EstoqueRoutingModule]
})
export class EstoqueModule {}
```

- [ ] **Step 2: Criar módulo Financeiro**

```typescript
// frontend/src/app/modules/financeiro/financeiro.service.ts
import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

export interface FinanceiroResumo {
  totalFaturado: number;
  totalLucro: number;
  totalVendas: number;
  ticketMedio: number;
}

@Injectable({ providedIn: 'root' })
export class FinanceiroService {
  private url = 'http://localhost:8080/api/financeiro';
  constructor(private http: HttpClient) {}
  resumo(mes: number, ano: number): Observable<FinanceiroResumo> {
    return this.http.get<FinanceiroResumo>(`${this.url}/resumo?mes=${mes}&ano=${ano}`);
  }
}
```

```typescript
// frontend/src/app/modules/financeiro/financeiro/financeiro.component.ts
import { Component, OnInit } from '@angular/core';
import { FinanceiroService, FinanceiroResumo } from '../financeiro.service';

@Component({
  selector: 'app-financeiro',
  templateUrl: './financeiro.component.html',
  styleUrls: ['./financeiro.component.scss']
})
export class FinanceiroComponent implements OnInit {
  resumo: FinanceiroResumo | null = null;
  mes = new Date().getMonth() + 1;
  ano = new Date().getFullYear();

  constructor(private service: FinanceiroService) {}
  ngOnInit(): void { this.carregar(); }
  carregar(): void { this.service.resumo(this.mes, this.ano).subscribe(r => this.resumo = r); }
}
```

```html
<!-- frontend/src/app/modules/financeiro/financeiro/financeiro.component.html -->
<div class="page-content">
  <div class="toolbar" style="display:flex;gap:12px;align-items:center;margin-bottom:24px;">
    <h2>Financeiro</h2>
    <mat-form-field appearance="outline" style="width:90px">
      <mat-label>Mês</mat-label>
      <mat-select [(ngModel)]="mes" (ngModelChange)="carregar()">
        <mat-option *ngFor="let m of [1,2,3,4,5,6,7,8,9,10,11,12]" [value]="m">{{ m }}</mat-option>
      </mat-select>
    </mat-form-field>
    <mat-form-field appearance="outline" style="width:100px">
      <mat-label>Ano</mat-label>
      <mat-select [(ngModel)]="ano" (ngModelChange)="carregar()">
        <mat-option *ngFor="let a of [2024,2025,2026]" [value]="a">{{ a }}</mat-option>
      </mat-select>
    </mat-form-field>
  </div>
  <div class="cards" *ngIf="resumo">
    <mat-card>
      <mat-card-title>Faturamento</mat-card-title>
      <mat-card-content>R$ {{ resumo.totalFaturado | number:'1.2-2' }}</mat-card-content>
    </mat-card>
    <mat-card>
      <mat-card-title>Lucro Bruto</mat-card-title>
      <mat-card-content>R$ {{ resumo.totalLucro | number:'1.2-2' }}</mat-card-content>
    </mat-card>
    <mat-card>
      <mat-card-title>Total de Vendas</mat-card-title>
      <mat-card-content>{{ resumo.totalVendas }}</mat-card-content>
    </mat-card>
    <mat-card>
      <mat-card-title>Ticket Médio</mat-card-title>
      <mat-card-content>R$ {{ resumo.ticketMedio | number:'1.2-2' }}</mat-card-content>
    </mat-card>
  </div>
</div>
```

```scss
// frontend/src/app/modules/financeiro/financeiro/financeiro.component.scss
.cards { display: flex; gap: 24px; flex-wrap: wrap; }
mat-card { min-width: 200px; }
mat-card-title { font-size: 0.9rem; color: #666; }
mat-card-content { font-size: 1.8rem; font-weight: 700; color: #0d1b4b; margin-top: 8px; }
```

```typescript
// frontend/src/app/modules/financeiro/financeiro.routes.ts
import { NgModule } from '@angular/core';
import { RouterModule, Routes } from '@angular/router';
import { FinanceiroComponent } from './financeiro/financeiro.component';
const routes: Routes = [{ path: '', component: FinanceiroComponent }];
@NgModule({ imports: [RouterModule.forChild(routes)], exports: [RouterModule] })
export class FinanceiroRoutingModule {}
```

```typescript
// frontend/src/app/modules/financeiro/financeiro.module.ts
import { NgModule } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { MatCardModule } from '@angular/material/card';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatSelectModule } from '@angular/material/select';
import { FinanceiroComponent } from './financeiro/financeiro.component';
import { FinanceiroRoutingModule } from './financeiro.routes';
@NgModule({
  declarations: [FinanceiroComponent],
  imports: [CommonModule, FormsModule, MatCardModule, MatFormFieldModule, MatSelectModule, FinanceiroRoutingModule]
})
export class FinanceiroModule {}
```

- [ ] **Step 3: Criar módulo Pagamentos**

```typescript
// frontend/src/app/modules/pagamentos/pagamentos.service.ts
import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { ApiBaseService } from '../shared/api-base.service';

export interface Pagamento {
  id: number;
  vendaId: number;
  tipo: string;
  valor: number;
  parcelas: number;
}

@Injectable({ providedIn: 'root' })
export class PagamentosService extends ApiBaseService<Pagamento> {
  constructor(http: HttpClient) { super(http, 'pagamentos'); }
}
```

```typescript
// frontend/src/app/modules/pagamentos/pagamentos-list/pagamentos-list.component.ts
import { Component, OnInit } from '@angular/core';
import { PagamentosService, Pagamento } from '../pagamentos.service';

@Component({
  selector: 'app-pagamentos-list',
  templateUrl: './pagamentos-list.component.html',
  styleUrls: ['./pagamentos-list.component.scss']
})
export class PagamentosListComponent implements OnInit {
  pagamentos: Pagamento[] = [];
  colunas = ['vendaId', 'tipo', 'valor', 'parcelas'];

  constructor(private service: PagamentosService) {}
  ngOnInit(): void { this.service.listar().subscribe(p => this.pagamentos = p); }
}
```

```html
<!-- frontend/src/app/modules/pagamentos/pagamentos-list/pagamentos-list.component.html -->
<div class="page-content">
  <h2 style="margin-bottom:16px">Pagamentos</h2>
  <table mat-table [dataSource]="pagamentos" class="mat-elevation-z2">
    <ng-container matColumnDef="vendaId">
      <th mat-header-cell *matHeaderCellDef>Venda #</th>
      <td mat-cell *matCellDef="let p">{{ p.vendaId }}</td>
    </ng-container>
    <ng-container matColumnDef="tipo">
      <th mat-header-cell *matHeaderCellDef>Tipo</th>
      <td mat-cell *matCellDef="let p">{{ p.tipo }}</td>
    </ng-container>
    <ng-container matColumnDef="valor">
      <th mat-header-cell *matHeaderCellDef>Valor</th>
      <td mat-cell *matCellDef="let p">R$ {{ p.valor | number:'1.2-2' }}</td>
    </ng-container>
    <ng-container matColumnDef="parcelas">
      <th mat-header-cell *matHeaderCellDef>Parcelas</th>
      <td mat-cell *matCellDef="let p">{{ p.parcelas }}x</td>
    </ng-container>
    <tr mat-header-row *matHeaderRowDef="colunas"></tr>
    <tr mat-row *matRowDef="let row; columns: colunas;"></tr>
  </table>
</div>
```

```scss
// frontend/src/app/modules/pagamentos/pagamentos-list/pagamentos-list.component.scss
table { width: 100%; }
```

```typescript
// frontend/src/app/modules/pagamentos/pagamentos.routes.ts
import { NgModule } from '@angular/core';
import { RouterModule, Routes } from '@angular/router';
import { PagamentosListComponent } from './pagamentos-list/pagamentos-list.component';
const routes: Routes = [{ path: '', component: PagamentosListComponent }];
@NgModule({ imports: [RouterModule.forChild(routes)], exports: [RouterModule] })
export class PagamentosRoutingModule {}
```

```typescript
// frontend/src/app/modules/pagamentos/pagamentos.module.ts
import { NgModule } from '@angular/core';
import { CommonModule } from '@angular/common';
import { MatTableModule } from '@angular/material/table';
import { PagamentosListComponent } from './pagamentos-list/pagamentos-list.component';
import { PagamentosRoutingModule } from './pagamentos.routes';
@NgModule({
  declarations: [PagamentosListComponent],
  imports: [CommonModule, MatTableModule, PagamentosRoutingModule]
})
export class PagamentosModule {}
```

- [ ] **Step 4: Criar módulo Livro Caixa**

```typescript
// frontend/src/app/modules/livro-caixa/livro-caixa.service.ts
import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

export interface MovimentoCaixa {
  id: number;
  caixaId: number;
  tipo: string;
  valor: number;
  data: string;
}

@Injectable({ providedIn: 'root' })
export class LivroCaixaService {
  private url = 'http://localhost:8080/api/livro-caixa';
  constructor(private http: HttpClient) {}
  extrato(): Observable<MovimentoCaixa[]> { return this.http.get<MovimentoCaixa[]>(this.url); }
}
```

```typescript
// frontend/src/app/modules/livro-caixa/livro-caixa/livro-caixa.component.ts
import { Component, OnInit } from '@angular/core';
import { LivroCaixaService, MovimentoCaixa } from '../livro-caixa.service';

@Component({
  selector: 'app-livro-caixa',
  templateUrl: './livro-caixa.component.html',
  styleUrls: ['./livro-caixa.component.scss']
})
export class LivroCaixaComponent implements OnInit {
  movimentos: MovimentoCaixa[] = [];
  colunas = ['data', 'caixaId', 'tipo', 'valor'];

  constructor(private service: LivroCaixaService) {}
  ngOnInit(): void { this.service.extrato().subscribe(m => this.movimentos = m); }
}
```

```html
<!-- frontend/src/app/modules/livro-caixa/livro-caixa/livro-caixa.component.html -->
<div class="page-content">
  <h2 style="margin-bottom:16px">Livro Caixa</h2>
  <table mat-table [dataSource]="movimentos" class="mat-elevation-z2">
    <ng-container matColumnDef="data">
      <th mat-header-cell *matHeaderCellDef>Data</th>
      <td mat-cell *matCellDef="let m">{{ m.data | date:'dd/MM/yyyy HH:mm' }}</td>
    </ng-container>
    <ng-container matColumnDef="caixaId">
      <th mat-header-cell *matHeaderCellDef>Caixa #</th>
      <td mat-cell *matCellDef="let m">{{ m.caixaId }}</td>
    </ng-container>
    <ng-container matColumnDef="tipo">
      <th mat-header-cell *matHeaderCellDef>Tipo</th>
      <td mat-cell *matCellDef="let m">{{ m.tipo }}</td>
    </ng-container>
    <ng-container matColumnDef="valor">
      <th mat-header-cell *matHeaderCellDef>Valor</th>
      <td mat-cell *matCellDef="let m">R$ {{ m.valor | number:'1.2-2' }}</td>
    </ng-container>
    <tr mat-header-row *matHeaderRowDef="colunas"></tr>
    <tr mat-row *matRowDef="let row; columns: colunas;"></tr>
  </table>
</div>
```

```scss
// frontend/src/app/modules/livro-caixa/livro-caixa/livro-caixa.component.scss
table { width: 100%; }
```

```typescript
// frontend/src/app/modules/livro-caixa/livro-caixa.routes.ts
import { NgModule } from '@angular/core';
import { RouterModule, Routes } from '@angular/router';
import { LivroCaixaComponent } from './livro-caixa/livro-caixa.component';
const routes: Routes = [{ path: '', component: LivroCaixaComponent }];
@NgModule({ imports: [RouterModule.forChild(routes)], exports: [RouterModule] })
export class LivroCaixaRoutingModule {}
```

```typescript
// frontend/src/app/modules/livro-caixa/livro-caixa.module.ts
import { NgModule } from '@angular/core';
import { CommonModule } from '@angular/common';
import { MatTableModule } from '@angular/material/table';
import { LivroCaixaComponent } from './livro-caixa/livro-caixa.component';
import { LivroCaixaRoutingModule } from './livro-caixa.routes';
@NgModule({
  declarations: [LivroCaixaComponent],
  imports: [CommonModule, MatTableModule, LivroCaixaRoutingModule]
})
export class LivroCaixaModule {}
```

- [ ] **Step 5: Criar módulo Loja (Editar Loja — ADMIN only)**

```typescript
// frontend/src/app/modules/loja/loja.service.ts
import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

export interface Loja {
  id: number;
  nome: string;
  cnpj: string;
  endereco: string;
  telefone: string;
}

@Injectable({ providedIn: 'root' })
export class LojaService {
  private url = 'http://localhost:8080/api/loja';
  constructor(private http: HttpClient) {}
  buscar(): Observable<Loja> { return this.http.get<Loja>(this.url); }
  atualizar(loja: Partial<Loja>): Observable<Loja> { return this.http.put<Loja>(this.url, loja); }
}
```

```typescript
// frontend/src/app/modules/loja/loja-form/loja-form.component.ts
import { Component, OnInit } from '@angular/core';
import { FormBuilder, FormGroup, Validators } from '@angular/forms';
import { LojaService } from '../loja.service';

@Component({
  selector: 'app-loja-form',
  templateUrl: './loja-form.component.html',
  styleUrls: ['./loja-form.component.scss']
})
export class LojaFormComponent implements OnInit {
  form: FormGroup;
  salvo = false;

  constructor(private fb: FormBuilder, private service: LojaService) {
    this.form = this.fb.group({
      nome:     ['', Validators.required],
      cnpj:     [''],
      endereco: [''],
      telefone: ['']
    });
  }

  ngOnInit(): void {
    this.service.buscar().subscribe(l => this.form.patchValue(l));
  }

  salvar(): void {
    if (this.form.invalid) return;
    this.service.atualizar(this.form.value).subscribe(() => { this.salvo = true; });
  }
}
```

```html
<!-- frontend/src/app/modules/loja/loja-form/loja-form.component.html -->
<div class="page-content">
  <h2 style="margin-bottom:24px">Editar Loja</h2>
  <form [formGroup]="form" class="form-stack">
    <mat-form-field appearance="outline">
      <mat-label>Nome da Loja *</mat-label>
      <input matInput formControlName="nome" />
    </mat-form-field>
    <mat-form-field appearance="outline">
      <mat-label>CNPJ</mat-label>
      <input matInput formControlName="cnpj" />
    </mat-form-field>
    <mat-form-field appearance="outline">
      <mat-label>Endereço</mat-label>
      <input matInput formControlName="endereco" />
    </mat-form-field>
    <mat-form-field appearance="outline">
      <mat-label>Telefone</mat-label>
      <input matInput formControlName="telefone" />
    </mat-form-field>
    <div *ngIf="salvo" class="ok">Loja salva com sucesso!</div>
    <button mat-raised-button color="primary" (click)="salvar()">Salvar</button>
  </form>
</div>
```

```scss
// frontend/src/app/modules/loja/loja-form/loja-form.component.scss
.form-stack { display: flex; flex-direction: column; max-width: 480px; gap: 8px; }
.ok { color: #2e7d32; margin-bottom: 8px; }
```

```typescript
// frontend/src/app/modules/loja/loja.routes.ts
import { NgModule } from '@angular/core';
import { RouterModule, Routes } from '@angular/router';
import { LojaFormComponent } from './loja-form/loja-form.component';
const routes: Routes = [{ path: '', component: LojaFormComponent }];
@NgModule({ imports: [RouterModule.forChild(routes)], exports: [RouterModule] })
export class LojaRoutingModule {}
```

```typescript
// frontend/src/app/modules/loja/loja.module.ts
import { NgModule } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ReactiveFormsModule } from '@angular/forms';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatButtonModule } from '@angular/material/button';
import { LojaFormComponent } from './loja-form/loja-form.component';
import { LojaRoutingModule } from './loja.routes';
@NgModule({
  declarations: [LojaFormComponent],
  imports: [CommonModule, ReactiveFormsModule, MatFormFieldModule, MatInputModule, MatButtonModule, LojaRoutingModule]
})
export class LojaModule {}
```

- [ ] **Step 6: Commit de todos os módulos**

```bash
git add frontend/src/app/modules/
git commit -m "feat: add estoque, financeiro, pagamentos, livro-caixa, loja modules"
```

---

## Task 7: Build final e smoke test completo

- [ ] **Step 1: Build de produção**

```bash
cd frontend && ng build --configuration production
```
Expected: `Build at: ...` sem erros, pasta `dist/frontend/` criada.

- [ ] **Step 2: Smoke test manual com backend rodando**

```bash
cd frontend && ng serve
```

1. `http://localhost:4200` → redireciona para `/login`
2. Login `admin`/`admin123` → redireciona para `/home`
3. Grid 10 módulos visível
4. Clicar em Vendas → tabela (vazia se não há dados)
5. Clicar em Produtos → tabela + botão Novo Produto → modal abre
6. Clicar em Clientes → tabela + modal funciona
7. Clicar em Financeiro → cards de resumo
8. Clicar em Sair → volta para `/login`

- [ ] **Step 3: Commit final**

```bash
git add .
git commit -m "feat: OmniStock frontend completo — todos os módulos funcionais"
```
