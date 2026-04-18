import { Component, OnInit, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, FormGroup, Validators, ReactiveFormsModule } from '@angular/forms';
import { MatButtonModule } from '@angular/material/button';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { LojaService } from '../loja.service';

@Component({
  selector: 'app-loja-form',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, MatButtonModule, MatFormFieldModule, MatInputModule],
  templateUrl: './loja-form.component.html',
  styleUrls: ['./loja-form.component.scss']
})
export class LojaFormComponent implements OnInit {
  private fb = inject(FormBuilder);
  private service = inject(LojaService);

  form: FormGroup = this.fb.group({
    nome:     ['', Validators.required],
    cnpj:     [''],
    endereco: [''],
    telefone: ['']
  });
  salvo = false;

  ngOnInit(): void {
    this.service.buscar().subscribe(l => this.form.patchValue(l));
  }

  salvar(): void {
    if (this.form.invalid) return;
    this.service.atualizar(this.form.value).subscribe(() => { this.salvo = true; });
  }
}
