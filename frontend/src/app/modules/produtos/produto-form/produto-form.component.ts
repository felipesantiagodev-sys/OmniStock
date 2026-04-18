import { Component, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, FormGroup, Validators, ReactiveFormsModule } from '@angular/forms';
import { MatDialogRef, MAT_DIALOG_DATA, MatDialogModule } from '@angular/material/dialog';
import { MatButtonModule } from '@angular/material/button';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { Produto } from '../produtos.service';

@Component({
  selector: 'app-produto-form',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, MatDialogModule, MatButtonModule, MatFormFieldModule, MatInputModule],
  templateUrl: './produto-form.component.html'
})
export class ProdutoFormComponent {
  private fb = inject(FormBuilder);
  dialogRef = inject(MatDialogRef<ProdutoFormComponent>);
  data: Produto | null = inject(MAT_DIALOG_DATA);

  form: FormGroup = this.fb.group({
    nome:         [this.data?.nome ?? '',    Validators.required],
    codigo:       [this.data?.codigo ?? ''],
    precoCusto:   [this.data?.precoCusto ?? 0, Validators.required],
    precoVenda:   [this.data?.precoVenda ?? 0, Validators.required],
    estoqueAtual: [this.data?.estoqueAtual ?? 0],
    estoqueMinimo:[this.data?.estoqueMinimo ?? 0]
  });

  salvar(): void {
    if (this.form.invalid) return;
    this.dialogRef.close(this.form.value);
  }

  cancelar(): void { this.dialogRef.close(); }
}
