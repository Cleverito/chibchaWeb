import { Component } from '@angular/core';

import { Icono } from '../../../../shared/components/icono/icono';
import { fechaIso, fechaLarga } from '../../../../shared/util/formato';
import { NOMBRE_NIVEL, NivelSoporte } from '../../../seguridad/modelos/usuario';
import { CARGOS, PerfilDetalle, TIPOS_DOCUMENTO_PERSONA, TipoDocumento } from '../../modelos/perfil';
import { obligatorio } from '../../validacion';
import { Bloqueado, Campo } from '../comun/campo';
import { CuentaAsociada } from '../comun/cuenta-asociada';
import { Fecha } from '../comun/fecha';
import { FormularioPerfil } from '../comun/formulario-perfil';
import { Opciones } from '../comun/opciones';
import { ResultadoPerfilModal } from '../comun/resultado-perfil';

const NO_APLICA = '';

/** GDP-01 Completar y GDP-02 Modificar perfil de empleado (figuras 52 a 55). */
@Component({
  selector: 'app-form-empleado',
  imports: [Bloqueado, Campo, CuentaAsociada, Fecha, Icono, Opciones, ResultadoPerfilModal],
  templateUrl: './form-empleado.html',
})
export class FormEmpleado extends FormularioPerfil {
  protected readonly tiposDocumento = TIPOS_DOCUMENTO_PERSONA;
  protected readonly nombreNivel: Record<string, string> = { ...NOMBRE_NIVEL, [NO_APLICA]: 'No aplica' };
  protected readonly niveles = [
    { valor: NO_APLICA, nombre: 'No aplica' },
    ...(['NIVEL1', 'NIVEL2', 'NIVEL3'] as NivelSoporte[]).map((n) => ({ valor: n as string, nombre: NOMBRE_NIVEL[n] })),
  ];
  protected readonly fechaLarga = fechaLarga;

  protected cargos(): string[] {
    const actual = this.v('cargo');
    return actual && !CARGOS.includes(actual) ? [actual, ...CARGOS] : CARGOS;
  }

  protected nombreDocumento(tipo: string): string {
    return this.tiposDocumento.find((t) => t.valor === tipo)?.nombre ?? tipo;
  }

  protected valoresIniciales(perfil: PerfilDetalle): Record<string, string> {
    const d = perfil.datos;
    return {
      nombres: d?.nombres ?? '',
      apellidos: d?.apellidos ?? '',
      tipoDocumento: d?.tipoDocumento ?? 'CC',
      numeroDocumento: d?.numeroDocumento ?? '',
      correoContacto: d?.correoContacto ?? '',
      telefono: d?.telefono ?? '',
      direccion: d?.direccion ?? '',
      cargo: perfil.empleado?.cargo ?? CARGOS[0],
      fechaIngreso: perfil.empleado?.fechaIngreso ?? fechaIso(),
      nivelSoporte: perfil.empleado?.nivelSoporte ?? (perfil.cuenta.rol === 'SOPORTE_TECNICO' ? 'NIVEL1' : NO_APLICA),
    };
  }

  protected enviar(evento: Event): void {
    evento.preventDefault();
    const nivel = (this.v('nivelSoporte') || null) as NivelSoporte | null;
    const errores = {
      ...this.validarPersona(),
      ...(obligatorio(this.v('cargo')) ? { Cargo: 'Obligatorio' } : {}),
      ...(this.completando() && !this.v('fechaIngreso') ? { 'Fecha de ingreso': 'Obligatorio' } : {}),
      ...(!nivel && this.perfil().cuenta.rol === 'SOPORTE_TECNICO'
        ? { 'Nivel de soporte': 'Obligatorio para soporte técnico' } : {}),
    };
    const solicitud = {
      datos: this.datos(this.v('tipoDocumento') as TipoDocumento),
      cargo: this.v('cargo'),
      nivelSoporte: nivel,
      fechaIngreso: this.v('fechaIngreso') || null,
    };
    const id = this.perfil().idPerfil;
    this.guardar(errores,
      () => this.completando()
        ? this.api.completarPerfilEmpleado(id, solicitud)
        : this.api.modificarPerfilEmpleado(id, solicitud),
      (guardado) => this.exito('empleado', guardado, this.completando()
        ? [
            { etiqueta: 'Cargo', valor: guardado.empleado?.cargo ?? '—' },
            { etiqueta: 'Nivel de soporte', valor: this.nombreNivel[guardado.empleado?.nivelSoporte ?? NO_APLICA] },
            { etiqueta: 'Estado del perfil', valor: 'Activo', insignia: true },
          ]
        : this.cambios()));
  }

  /** Filas de la ventana "actualizado": cada campo que cambió con su valor nuevo. */
  private cambios() {
    const etiquetas: [string, string][] = [
      ['nombres', 'Nombres'], ['apellidos', 'Apellidos'], ['correoContacto', 'Correo de contacto'],
      ['telefono', 'Teléfono'], ['direccion', 'Dirección'], ['cargo', 'Cargo'], ['nivelSoporte', 'Nivel de soporte'],
    ];
    return etiquetas.filter(([campo]) => this.cambio(campo)).map(([campo, etiqueta]) => ({
      etiqueta,
      valor: campo === 'nivelSoporte' ? this.nombreNivel[this.v(campo)] : this.v(campo),
    }));
  }
}
