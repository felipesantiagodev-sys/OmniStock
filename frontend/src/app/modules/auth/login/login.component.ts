import { Component, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, FormGroup, Validators, ReactiveFormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { MatButtonModule } from '@angular/material/button';
import { MatInputModule } from '@angular/material/input';
import { MatFormFieldModule } from '@angular/material/form-field';
import { AuthService } from '../../../core/services/auth.service';

@Component({
  selector: 'app-login',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, MatButtonModule, MatInputModule, MatFormFieldModule],
  templateUrl: './login.component.html',
  styleUrls: ['./login.component.scss']
})
export class LoginComponent {
  private fb = inject(FormBuilder);
  private auth = inject(AuthService);
  private router = inject(Router);

  form: FormGroup = this.fb.group({
    login: ['', Validators.required],
    senha: ['', Validators.required]
  });
  erro = '';
  carregando = false;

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
