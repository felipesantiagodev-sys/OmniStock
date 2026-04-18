import { Component, OnInit, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { MatTableModule } from '@angular/material/table';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatDialog, MatDialogModule } from '@angular/material/dialog';
import { ProdutosService, Produto } from '../produtos.service';
import { ProdutoFormComponent } from '../produto-form/produto-form.component';

@Component({
  selector: 'app-produtos-list',
  standalone: true,
  imports: [CommonModule, MatTableModule, MatButtonModule, MatIconModule, MatDialogModule],
  templateUrl: './produtos-list.component.html',
  styleUrls: ['./produtos-list.component.scss']
})
export class ProdutosListComponent implements OnInit {
  private service = inject(ProdutosService);
  private dialog = inject(MatDialog);

  produtos: Produto[] = [];
  colunas = ['nome', 'codigo', 'precoVenda', 'estoque', 'acoes'];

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
