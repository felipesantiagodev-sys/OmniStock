import { Component, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, FormGroup, Validators, ReactiveFormsModule } from '@angular/forms';
import { MatDialogRef, MAT_DIALOG_DATA, MatDialogModule } from '@angular/material/dialog';
import { MatButtonModule } from '@angular/material/button';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { Cliente } from '../clientes.service';

@Component({
  selector: 'app-cliente-form',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, MatDialogModule, MatButtonModule, MatFormFieldModule, MatInputModule],
  templateUrl: './cliente-form.component.html'
})
export class ClienteFormComponent {
  private fb = inject(FormBuilder);
  dialogRef = inject(MatDialogRef<ClienteFormComponent>);
  data: Cliente | null = inject(MAT_DIALOG_DATA);

  form: FormGroup = this.fb.group({
    nome:     [this.data?.nome ?? '',     Validators.required],
    cpf:      [this.data?.cpf ?? ''],
    telefone: [this.data?.telefone ?? ''],
    email:    [this.data?.email ?? '']
  });

  salvar(): void {
    if (this.form.invalid) return;
    this.dialogRef.close(this.form.value);
  }

  cancelar(): void { this.dialogRef.close(); }
}
