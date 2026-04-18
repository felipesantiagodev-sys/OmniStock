import { Component, OnInit, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { MatTableModule } from '@angular/material/table';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatDialog, MatDialogModule } from '@angular/material/dialog';
import { ClientesService, Cliente } from '../clientes.service';
import { ClienteFormComponent } from '../cliente-form/cliente-form.component';

@Component({
  selector: 'app-clientes-list',
  standalone: true,
  imports: [CommonModule, MatTableModule, MatButtonModule, MatIconModule, MatDialogModule],
  templateUrl: './clientes-list.component.html',
  styleUrls: ['./clientes-list.component.scss']
})
export class ClientesListComponent implements OnInit {
  private service = inject(ClientesService);
  private dialog = inject(MatDialog);

  clientes: Cliente[] = [];
  colunas = ['nome', 'cpf', 'telefone', 'email', 'acoes'];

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
