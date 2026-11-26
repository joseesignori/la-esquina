import { Component, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Avisos } from '../../compartido/avisos';
import { Api, mensajeDeError } from '../../nucleo/api';
import { Proveedor } from '../../nucleo/modelos';

/** Mantenimiento de proveedores (solo propietario). */
@Component({
  selector: 'app-proveedores',
  imports: [FormsModule, Avisos],
  templateUrl: './proveedores.html',
})
export class Proveedores {
  private readonly api = inject(Api);

  protected readonly proveedores = signal<Proveedor[]>([]);
  protected readonly nombre = signal('');
  protected readonly telefono = signal('');
  protected readonly ok = signal('');
  protected readonly error = signal('');

  constructor() {
    this.cargar();
  }

  private cargar(): void {
    this.api.proveedores().subscribe({
      next: (lista) => this.proveedores.set(lista),
      error: (e) => this.error.set(mensajeDeError(e)),
    });
  }

  protected crear(): void {
    this.ok.set('');
    this.error.set('');
    this.api.crearProveedor(this.nombre(), this.telefono()).subscribe({
      next: () => {
        this.ok.set('Proveedor creado.');
        this.nombre.set('');
        this.telefono.set('');
        this.cargar();
      },
      error: (e) => this.error.set(mensajeDeError(e)),
    });
  }
}
