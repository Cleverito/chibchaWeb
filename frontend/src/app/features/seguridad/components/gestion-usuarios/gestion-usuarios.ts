import { Component, OnInit, inject, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { forkJoin } from 'rxjs';

import { leerError } from '../../../../core/modelos/error-respuesta';
import { NOMBRE_ROL, RolUsuario } from '../../../../core/modelos/rol-usuario';
import { Icono } from '../../../../shared/components/icono/icono';
import { numero } from '../../../../shared/util/formato';
import { Usuario } from '../../modelos/usuario';
import { UsuarioApiService } from '../../services/usuario-api.service';
import { EliminarUsuario } from '../eliminar-usuario/eliminar-usuario';
import { TablaUsuarios } from '../tabla-usuarios/tabla-usuarios';

/** Gestión de usuarios: buscar cuentas por correo o nombre y filtrar por rol (GDU-03). */
@Component({
  selector: 'app-gestion-usuarios',
  imports: [EliminarUsuario, Icono, RouterLink, TablaUsuarios],
  templateUrl: './gestion-usuarios.html',
})
export class GestionUsuarios implements OnInit {
  private readonly api = inject(UsuarioApiService);

  protected readonly texto = signal('');
  protected readonly rol = signal<RolUsuario | ''>('');
  protected readonly usuarios = signal<Usuario[] | null>(null);
  protected readonly total = signal(0);
  protected readonly error = signal<string | null>(null);
  protected readonly porEliminar = signal<Usuario | null>(null);

  protected readonly roles = Object.entries(NOMBRE_ROL) as [RolUsuario, string][];
  protected readonly numero = numero;

  ngOnInit(): void {
    this.buscar();
  }

  protected leer(evento: Event): string {
    return (evento.target as HTMLInputElement).value;
  }

  protected buscar(evento?: Event): void {
    evento?.preventDefault();
    forkJoin({
      usuarios: this.api.listarUsuarios(this.texto(), this.rol()),
      resumen: this.api.resumen(),
    }).subscribe({
      next: ({ usuarios, resumen }) => {
        this.error.set(null);
        this.usuarios.set(usuarios);
        this.total.set(resumen.totalCuentas);
      },
      error: (error) => this.error.set(leerError(error).mensaje),
    });
  }

  protected finEliminar(eliminado: boolean): void {
    this.porEliminar.set(null);
    if (eliminado) this.buscar();
  }
}
