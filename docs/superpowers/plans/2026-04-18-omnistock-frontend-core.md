# OmniStock Frontend Core — Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Criar o projeto Angular 19 com Angular Material, autenticação JWT, navbar e tela Home (grid de módulos).

**Architecture:** SPA Angular 19 com lazy-loading por módulo. `CoreModule` centraliza autenticação, guards e interceptors. O `AppModule` define rotas raiz; cada feature é um módulo separado carregado sob demanda.

**Tech Stack:** Angular 19, Angular Material 19, Angular Router, HttpClient, Reactive Forms.

**Pré-requisito:** Backend do Plano 1 rodando em `http://localhost:8080`.

---

## Mapa de Arquivos

```
frontend/
├── angular.json
├── package.json
├── tsconfig.json
└── src/
    ├── main.ts
    ├── index.html
    ├── styles.scss
    └── app/
        ├── app.component.ts
        ├── app.component.html
        ├── app.component.scss
        ├── app.routes.ts
        ├── app.config.ts
        ├── core/
        │   ├── services/
        │   │   └── auth.service.ts
        │   ├── interceptors/
        │   │   └── jwt.interceptor.ts
        │   └── guards/
        │       ├── auth.guard.ts
        │       └── role.guard.ts
        └── modules/
            ├── auth/
            │   ├── login/
            │   │   ├── login.component.ts
            │   │   ├── login.component.html
            │   │   └── login.component.scss
            │   └── auth.routes.ts
            └── home/
                ├── home.component.ts
                ├── home.component.html
                ├── home.component.scss
                └── home.routes.ts
```

---

## Task 1: Setup Angular 19

**Files:**
- Create: `frontend/` (gerado via Angular CLI)

- [ ] **Step 1: Verificar versão do Node e instalar Angular CLI 19**

```bash
node --version
# Precisa ser >= 18.x
npm install -g @angular/cli@19
ng version
```
Expected: `Angular CLI: 19.x.x`

- [ ] **Step 2: Criar projeto Angular 19 sem standalone routing separado (usa app.routes.ts)**

```bash
ng new frontend \
  --routing=true \
  --style=scss \
  --standalone=false \
  --skip-git=true \
  --directory=frontend
```

- [ ] **Step 3: Entrar na pasta e instalar Angular Material**

```bash
cd frontend && ng add @angular/material
```
Quando perguntar:
- Theme: **Custom** (ou qualquer um, vamos sobrescrever)
- Global typography: **Yes**
- Animations: **Yes (enabled)**

- [ ] **Step 4: Verificar que o app sobe**

```bash
cd frontend && ng serve
```
Abrir `http://localhost:4200`. Expected: Página padrão Angular.

Parar com Ctrl+C.

- [ ] **Step 5: Commit**

```bash
cd ..
git add frontend/
git commit -m "feat: scaffold Angular 19 project with Angular Material"
```

---

## Task 2: Tema Global e Estilos

**Files:**
- Modify: `frontend/src/styles.scss`
- Modify: `frontend/src/index.html`

- [ ] **Step 1: Atualizar `frontend/src/styles.scss`**

```scss
@use '@angular/material' as mat;
@include mat.core();

$primary: mat.define-palette(mat.$indigo-palette, 900);
$accent:  mat.define-palette(mat.$orange-palette, 600);

$theme: mat.define-light-theme((
  color: (primary: $primary, accent: $accent),
  typography: mat.define-typography-config(),
  density: 0
));

@include mat.all-component-themes($theme);

* { box-sizing: border-box; margin: 0; padding: 0; }

body {
  font-family: Roboto, sans-serif;
  background: #f0f0f0;
}

.navbar {
  background: #0d1b4b;
  color: white;
  height: 56px;
  display: flex;
  align-items: center;
  padding: 0 16px;
  gap: 16px;
  border-bottom: 2px solid #c0392b;

  .brand { font-size: 1.3rem; font-weight: 700; margin-right: 16px; }
  a { color: white; text-decoration: none; font-size: 0.95rem; cursor: pointer; }
  a:hover { text-decoration: underline; }
  .spacer { flex: 1; }
}

.page-content {
  padding: 24px;
}
```

- [ ] **Step 2: Verificar que o app compila**

```bash
cd frontend && ng build --configuration development
```
Expected: `Build at: ... - Hash: ...` sem erros.

- [ ] **Step 3: Commit**

```bash
git add frontend/src/styles.scss
git commit -m "feat: apply OmniStock global theme (dark blue navbar, grey background)"
```

---

## Task 3: AuthService e JWT Interceptor

**Files:**
- Create: `frontend/src/app/core/services/auth.service.ts`
- Create: `frontend/src/app/core/interceptors/jwt.interceptor.ts`
- Create: `frontend/src/app/core/guards/auth.guard.ts`
- Create: `frontend/src/app/core/guards/role.guard.ts`

- [ ] **Step 1: Criar `auth.service.ts`**

```typescript
// frontend/src/app/core/services/auth.service.ts
import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Router } from '@angular/router';
import { tap } from 'rxjs/operators';
import { Observable } from 'rxjs';

interface LoginResponse {
  token: string;
  expiresIn: number;
  perfil: string;
}

@Injectable({ providedIn: 'root' })
export class AuthService {
  private readonly API = 'http://localhost:8080/auth';

  constructor(private http: HttpClient, private router: Router) {}

  login(login: string, senha: string): Observable<LoginResponse> {
    return this.http.post<LoginResponse>(`${this.API}/login`, { login, senha }).pipe(
      tap(res => {
        sessionStorage.setItem('token', res.token);
        sessionStorage.setItem('perfil', res.perfil);
      })
    );
  }

  logout(): void {
    sessionStorage.clear();
    this.router.navigate(['/login']);
  }

  getToken(): string | null {
    return sessionStorage.getItem('token');
  }

  getPerfil(): string | null {
    return sessionStorage.getItem('perfil');
  }

  isLoggedIn(): boolean {
    return !!this.getToken();
  }

  isAdmin(): boolean {
    return this.getPerfil() === 'ADMIN';
  }
}
```

- [ ] **Step 2: Criar `jwt.interceptor.ts`**

```typescript
// frontend/src/app/core/interceptors/jwt.interceptor.ts
import { Injectable } from '@angular/core';
import { HttpInterceptor, HttpRequest, HttpHandler } from '@angular/common/http';
import { AuthService } from '../services/auth.service';

@Injectable()
export class JwtInterceptor implements HttpInterceptor {
  constructor(private auth: AuthService) {}

  intercept(req: HttpRequest<unknown>, next: HttpHandler) {
    const token = this.auth.getToken();
    if (token) {
      req = req.clone({
        setHeaders: { Authorization: `Bearer ${token}` }
      });
    }
    return next.handle(req);
  }
}
```

- [ ] **Step 3: Criar `auth.guard.ts`**

```typescript
// frontend/src/app/core/guards/auth.guard.ts
import { Injectable } from '@angular/core';
import { CanActivate, Router } from '@angular/router';
import { AuthService } from '../services/auth.service';

@Injectable({ providedIn: 'root' })
export class AuthGuard implements CanActivate {
  constructor(private auth: AuthService, private router: Router) {}

  canActivate(): boolean {
    if (this.auth.isLoggedIn()) return true;
    this.router.navigate(['/login']);
    return false;
  }
}
```

- [ ] **Step 4: Criar `role.guard.ts`**

```typescript
// frontend/src/app/core/guards/role.guard.ts
import { Injectable } from '@angular/core';
import { CanActivate, Router } from '@angular/router';
import { AuthService } from '../services/auth.service';

@Injectable({ providedIn: 'root' })
export class RoleGuard implements CanActivate {
  constructor(private auth: AuthService, private router: Router) {}

  canActivate(): boolean {
    if (this.auth.isAdmin()) return true;
    this.router.navigate(['/home']);
    return false;
  }
}
```

- [ ] **Step 5: Registrar interceptor no `app.config.ts`**

```typescript
// frontend/src/app/app.config.ts
import { ApplicationConfig } from '@angular/core';
import { provideRouter } from '@angular/router';
import { provideHttpClient, withInterceptorsFromDi } from '@angular/common/http';
import { HTTP_INTERCEPTORS } from '@angular/common/http';
import { provideAnimations } from '@angular/platform-browser/animations';
import { routes } from './app.routes';
import { JwtInterceptor } from './core/interceptors/jwt.interceptor';

export const appConfig: ApplicationConfig = {
  providers: [
    provideRouter(routes),
    provideHttpClient(withInterceptorsFromDi()),
    provideAnimations(),
    { provide: HTTP_INTERCEPTORS, useClass: JwtInterceptor, multi: true }
  ]
};
```

- [ ] **Step 6: Compilar**

```bash
cd frontend && ng build --configuration development
```
Expected: sem erros.

- [ ] **Step 7: Commit**

```bash
git add frontend/src/app/core/
git commit -m "feat: add AuthService, JwtInterceptor, AuthGuard, RoleGuard"
```

---

## Task 4: Tela de Login

**Files:**
- Create: `frontend/src/app/modules/auth/login/login.component.ts`
- Create: `frontend/src/app/modules/auth/login/login.component.html`
- Create: `frontend/src/app/modules/auth/login/login.component.scss`
- Create: `frontend/src/app/modules/auth/auth.routes.ts`

- [ ] **Step 1: Criar `login.component.ts`**

```typescript
// frontend/src/app/modules/auth/login/login.component.ts
import { Component } from '@angular/core';
import { FormBuilder, FormGroup, Validators } from '@angular/forms';
import { Router } from '@angular/router';
import { AuthService } from '../../../core/services/auth.service';

@Component({
  selector: 'app-login',
  templateUrl: './login.component.html',
  styleUrls: ['./login.component.scss']
})
export class LoginComponent {
  form: FormGroup;
  erro = '';
  carregando = false;

  constructor(private fb: FormBuilder, private auth: AuthService, private router: Router) {
    this.form = this.fb.group({
      login: ['', Validators.required],
      senha: ['', Validators.required]
    });
  }

  entrar(): void {
    if (this.form.invalid) return;
    this.carregando = true;
    this.erro = '';
    const { login, senha } = this.form.value;
    this.auth.login(login, senha).subscribe({
      next: () => this.router.navigate(['/home']),
      error: () => {
        this.erro = 'Login ou senha inválidos.';
        this.carregando = false;
      }
    });
  }
}
```

- [ ] **Step 2: Criar `login.component.html`**

```html
<!-- frontend/src/app/modules/auth/login/login.component.html -->
<div class="login-wrapper">
  <div class="login-card">
    <form [formGroup]="form" (ngSubmit)="entrar()">
      <div class="field">
        <label>Login</label>
        <input matInput formControlName="login" type="text" />
      </div>
      <div class="field">
        <label>Senha</label>
        <input matInput formControlName="senha" type="password" />
      </div>
      <div class="erro" *ngIf="erro">{{ erro }}</div>
      <button mat-raised-button type="submit" [disabled]="carregando">
        {{ carregando ? 'Entrando...' : 'Entrar' }}
      </button>
      <a class="esqueci">Esqueci a senha</a>
    </form>
  </div>
</div>
```

- [ ] **Step 3: Criar `login.component.scss`**

```scss
.login-wrapper {
  display: flex;
  justify-content: center;
  align-items: center;
  height: 100vh;
  background: #000;
}

.login-card {
  background: #0d1b4b;
  padding: 48px 40px;
  width: 420px;
  border-radius: 4px;

  .field {
    margin-bottom: 20px;
    label { display: block; color: white; margin-bottom: 6px; }
    input {
      width: 100%;
      padding: 10px;
      border: 1px solid #ccc;
      background: white;
      font-size: 1rem;
    }
  }

  .erro { color: #ff6b6b; margin-bottom: 12px; font-size: 0.9rem; }

  button {
    width: 100%;
    padding: 10px;
    background: #c8d0e0;
    color: #000;
    font-size: 1rem;
    border: 1px solid #999;
    cursor: pointer;
    margin-bottom: 12px;
  }

  .esqueci {
    display: block;
    text-align: center;
    color: #7090c0;
    cursor: pointer;
    font-size: 0.9rem;
  }
}
```

- [ ] **Step 4: Criar `auth.routes.ts`**

```typescript
// frontend/src/app/modules/auth/auth.routes.ts
import { NgModule } from '@angular/core';
import { RouterModule, Routes } from '@angular/router';
import { LoginComponent } from './login/login.component';

const routes: Routes = [
  { path: '', component: LoginComponent }
];

@NgModule({
  imports: [RouterModule.forChild(routes)],
  exports: [RouterModule]
})
export class AuthRoutingModule {}
```

- [ ] **Step 5: Criar `auth.module.ts`**

```typescript
// frontend/src/app/modules/auth/auth.module.ts
import { NgModule } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ReactiveFormsModule } from '@angular/forms';
import { MatButtonModule } from '@angular/material/button';
import { MatInputModule } from '@angular/material/input';
import { LoginComponent } from './login/login.component';
import { AuthRoutingModule } from './auth.routes';

@NgModule({
  declarations: [LoginComponent],
  imports: [CommonModule, ReactiveFormsModule, MatButtonModule, MatInputModule, AuthRoutingModule]
})
export class AuthModule {}
```

- [ ] **Step 6: Atualizar `app.routes.ts`**

```typescript
// frontend/src/app/app.routes.ts
import { Routes } from '@angular/router';
import { AuthGuard } from './core/guards/auth.guard';

export const routes: Routes = [
  { path: 'login', loadChildren: () => import('./modules/auth/auth.module').then(m => m.AuthModule) },
  { path: '', redirectTo: 'login', pathMatch: 'full' },
];
```

- [ ] **Step 7: Compilar e testar visualmente**

```bash
cd frontend && ng serve
```
Abrir `http://localhost:4200`. Expected: tela de login com fundo preto e card azul escuro.

- [ ] **Step 8: Testar login funcional com backend rodando**

Digitar `admin` / `admin123` e clicar Entrar.
Expected: redireciona para `/home` (404 por ora, mas o redirect acontece).

Parar com Ctrl+C.

- [ ] **Step 9: Commit**

```bash
git add frontend/src/app/modules/auth/
git commit -m "feat: add login screen with JWT authentication"
```

---

## Task 5: Navbar e AppComponent

**Files:**
- Modify: `frontend/src/app/app.component.ts`
- Modify: `frontend/src/app/app.component.html`
- Modify: `frontend/src/app/app.component.scss`
- Modify: `frontend/src/app/app.module.ts`

- [ ] **Step 1: Atualizar `app.component.ts`**

```typescript
// frontend/src/app/app.component.ts
import { Component } from '@angular/core';
import { Router, NavigationEnd } from '@angular/router';
import { AuthService } from './core/services/auth.service';
import { filter } from 'rxjs/operators';

@Component({
  selector: 'app-root',
  templateUrl: './app.component.html',
  styleUrls: ['./app.component.scss']
})
export class AppComponent {
  showNavbar = false;

  constructor(private auth: AuthService, private router: Router) {
    this.router.events.pipe(
      filter(e => e instanceof NavigationEnd)
    ).subscribe((e: any) => {
      this.showNavbar = !e.url.includes('/login');
    });
  }

  sair(): void {
    this.auth.logout();
  }

  isAdmin(): boolean {
    return this.auth.isAdmin();
  }
}
```

- [ ] **Step 2: Atualizar `app.component.html`**

```html
<!-- frontend/src/app/app.component.html -->
<nav class="navbar" *ngIf="showNavbar">
  <span class="brand">OmniStock</span>
  <a routerLink="/home">Inicio</a>
  <a routerLink="/minha-loja">Minha loja</a>
  <a routerLink="/resultados">Resultados</a>
  <span class="spacer"></span>
  <a *ngIf="isAdmin()">Instalar</a>
  <a *ngIf="isAdmin()" routerLink="/opcoes">Opções</a>
  <a (click)="sair()">Sair</a>
</nav>
<router-outlet></router-outlet>
```

- [ ] **Step 3: Atualizar `app.component.scss`**

```scss
// (vazio — estilos do navbar estão em styles.scss global)
```

- [ ] **Step 4: Atualizar `app.module.ts` para incluir imports necessários**

```typescript
// frontend/src/app/app.module.ts
import { NgModule } from '@angular/core';
import { BrowserModule } from '@angular/platform-browser';
import { BrowserAnimationsModule } from '@angular/platform-browser/animations';
import { RouterModule } from '@angular/router';
import { CommonModule } from '@angular/common';
import { AppComponent } from './app.component';
import { routes } from './app.routes';
import { HTTP_INTERCEPTORS, HttpClientModule } from '@angular/common/http';
import { JwtInterceptor } from './core/interceptors/jwt.interceptor';

@NgModule({
  declarations: [AppComponent],
  imports: [
    BrowserModule,
    BrowserAnimationsModule,
    CommonModule,
    HttpClientModule,
    RouterModule.forRoot(routes)
  ],
  providers: [
    { provide: HTTP_INTERCEPTORS, useClass: JwtInterceptor, multi: true }
  ],
  bootstrap: [AppComponent]
})
export class AppModule {}
```

- [ ] **Step 5: Compilar**

```bash
cd frontend && ng build --configuration development
```
Expected: sem erros.

- [ ] **Step 6: Commit**

```bash
git add frontend/src/app/app.component.ts \
        frontend/src/app/app.component.html \
        frontend/src/app/app.component.scss \
        frontend/src/app/app.module.ts
git commit -m "feat: add navbar with auth-aware visibility"
```

---

## Task 6: Tela Home (Grid de Módulos)

**Files:**
- Create: `frontend/src/app/modules/home/home.component.ts`
- Create: `frontend/src/app/modules/home/home.component.html`
- Create: `frontend/src/app/modules/home/home.component.scss`
- Create: `frontend/src/app/modules/home/home.module.ts`
- Create: `frontend/src/app/modules/home/home.routes.ts`
- Modify: `frontend/src/app/app.routes.ts`

- [ ] **Step 1: Criar `home.component.ts`**

```typescript
// frontend/src/app/modules/home/home.component.ts
import { Component } from '@angular/core';
import { Router } from '@angular/router';
import { AuthService } from '../../core/services/auth.service';

interface Modulo {
  label: string;
  icon: string;
  rota: string;
  adminOnly?: boolean;
}

@Component({
  selector: 'app-home',
  templateUrl: './home.component.html',
  styleUrls: ['./home.component.scss']
})
export class HomeComponent {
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

  constructor(private router: Router, private auth: AuthService) {}

  get modulosVisiveis(): Modulo[] {
    return this.modulos.filter(m => !m.adminOnly || this.auth.isAdmin());
  }

  navegar(rota: string): void {
    this.router.navigate([rota]);
  }
}
```

- [ ] **Step 2: Criar `home.component.html`**

```html
<!-- frontend/src/app/modules/home/home.component.html -->
<div class="home-wrapper">
  <div class="modulos-grid">
    <div class="modulo-card" *ngFor="let m of modulosVisiveis" (click)="navegar(m.rota)">
      <mat-icon>{{ m.icon }}</mat-icon>
      <span>{{ m.label }}</span>
    </div>
  </div>
</div>
```

- [ ] **Step 3: Criar `home.component.scss`**

```scss
.home-wrapper {
  display: flex;
  justify-content: center;
  align-items: center;
  min-height: calc(100vh - 56px);
  background: #f0f0f0;
}

.modulos-grid {
  display: grid;
  grid-template-columns: repeat(5, 140px);
  gap: 32px;
}

.modulo-card {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 12px;
  cursor: pointer;
  padding: 16px;
  border-radius: 4px;
  transition: background 0.15s;

  &:hover { background: #e0e0e0; }

  mat-icon {
    font-size: 64px;
    width: 64px;
    height: 64px;
    color: #333;
  }

  span {
    font-size: 0.95rem;
    font-weight: 500;
    text-align: center;
    color: #222;
  }
}
```

- [ ] **Step 4: Criar `home.routes.ts` e `home.module.ts`**

```typescript
// frontend/src/app/modules/home/home.routes.ts
import { NgModule } from '@angular/core';
import { RouterModule, Routes } from '@angular/router';
import { HomeComponent } from './home.component';

const routes: Routes = [{ path: '', component: HomeComponent }];

@NgModule({
  imports: [RouterModule.forChild(routes)],
  exports: [RouterModule]
})
export class HomeRoutingModule {}
```

```typescript
// frontend/src/app/modules/home/home.module.ts
import { NgModule } from '@angular/core';
import { CommonModule } from '@angular/common';
import { MatIconModule } from '@angular/material/icon';
import { HomeComponent } from './home.component';
import { HomeRoutingModule } from './home.routes';

@NgModule({
  declarations: [HomeComponent],
  imports: [CommonModule, MatIconModule, HomeRoutingModule]
})
export class HomeModule {}
```

- [ ] **Step 5: Atualizar `app.routes.ts` para incluir home com guard**

```typescript
// frontend/src/app/app.routes.ts
import { Routes } from '@angular/router';
import { AuthGuard } from './core/guards/auth.guard';

export const routes: Routes = [
  { path: 'login', loadChildren: () => import('./modules/auth/auth.module').then(m => m.AuthModule) },
  {
    path: 'home',
    canActivate: [AuthGuard],
    loadChildren: () => import('./modules/home/home.module').then(m => m.HomeModule)
  },
  { path: '', redirectTo: 'login', pathMatch: 'full' }
];
```

- [ ] **Step 6: Servir e testar visualmente**

```bash
cd frontend && ng serve
```
1. Abrir `http://localhost:4200` → redireciona para `/login`
2. Fazer login com `admin`/`admin123` (backend precisa estar rodando)
3. Expected: redireciona para `/home` com grid 2x5 de módulos
4. Clicar em um módulo → navega para a rota (404 ainda, módulos serão feitos no Plano 3)

- [ ] **Step 7: Commit**

```bash
git add frontend/src/app/modules/home/ \
        frontend/src/app/app.routes.ts
git commit -m "feat: add home screen with 10 module cards grid"
```
