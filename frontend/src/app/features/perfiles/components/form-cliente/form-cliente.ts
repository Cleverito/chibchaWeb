import { Component } from '@angular/core';

import { Icono } from '../../../../shared/components/icono/icono';
import {
  NOMBRE_PERIODICIDAD,
  NOMBRE_PLAN,
  NOMBRE_PLATAFORMA,
  NombrePlan,
  PAISES,
  PerfilDetalle,
  Periodicidad,
  Plataforma,
  TIPOS_DOCUMENTO_PERSONA,
  TipoDocumento,
} from '../../modelos/perfil';
import { dominio, obligatorio, reunir } from '../../validacion';
import { Bloqueado, Campo } from '../comun/campo';
import { CuentaAsociada } from '../comun/cuenta-asociada';
import { FormularioPerfil } from '../comun/formulario-perfil';
import { Opciones } from '../comun/opciones';
import { FilaResultado, ResultadoPerfilModal } from '../comun/resultado-perfil';

const opciones = (nombres: Record<string, string>) =>
  Object.entries(nombres).map(([valor, nombre]) => ({ valor, nombre }));

/**
 * GDP-09 Completar y GDP-10 Modificar perfil de cliente, por el gestor
 * (figuras 64 a 66). El gestor asigna el plan de hosting; la tarjeta la
 * registra el cliente desde su propio perfil (paso 2b).
 */
@Component({
  selector: 'app-form-cliente',
  imports: [Bloqueado, Campo, CuentaAsociada, Icono, Opciones, ResultadoPerfilModal],
  templateUrl: './form-cliente.html',
})
export class FormCliente extends FormularioPerfil {
  protected readonly tiposDocumento = TIPOS_DOCUMENTO_PERSONA;
  protected readonly paises = PAISES;
  protected readonly planes = opciones(NOMBRE_PLAN);
  protected readonly periodicidades = opciones(NOMBRE_PERIODICIDAD);
  protected readonly plataformas = opciones(NOMBRE_PLATAFORMA);
  protected readonly nombrePlan = NOMBRE_PLAN as Record<string, string>;
  protected readonly nombrePeriodicidad = NOMBRE_PERIODICIDAD as Record<string, string>;

  protected nombreDocumento(tipo: string): string {
    return this.tiposDocumento.find((t) => t.valor === tipo)?.nombre ?? tipo;
  }

  protected valoresIniciales(perfil: PerfilDetalle): Record<string, string> {
    const d = perfil.datos;
    const sitio = perfil.cliente?.sitios[0];
    return {
      nombres: d?.nombres ?? '',
      apellidos: d?.apellidos ?? '',
      tipoDocumento: d?.tipoDocumento ?? 'CC',
      numeroDocumento: d?.numeroDocumento ?? '',
      correoContacto: d?.correoContacto ?? perfil.cuenta.correo,
      telefono: d?.telefono ?? '',
      pais: d?.pais ?? 'Colombia',
      ciudad: d?.ciudad ?? '',
      departamento: d?.departamento ?? '',
      codigoPostal: d?.codigoPostal ?? '',
      direccion: d?.direccion ?? '',
      nombreDominio: sitio?.nombreDominio ?? '',
      plataforma: sitio?.plataforma ?? 'WINDOWS',
      plan: perfil.cliente?.plan ?? 'PLATA',
      periodicidad: perfil.cliente?.periodicidad ?? 'MENSUAL',
    };
  }

  protected enviar(evento: Event): void {
    evento.preventDefault();
    const errores = {
      ...this.validarPersona(),
      ...reunir({
        País: this.completando() ? obligatorio(this.v('pais')) : null,
        Ciudad: this.completando() ? obligatorio(this.v('ciudad')) : null,
        'Nombre de dominio': this.completando() ? dominio(this.v('nombreDominio')) : null,
      }),
    };
    const solicitud = {
      datos: this.datos(this.v('tipoDocumento') as TipoDocumento),
      sitioWeb: this.completando()
        ? { nombreDominio: this.v('nombreDominio'), plataforma: this.v('plataforma') as Plataforma }
        : null,
      tarjeta: null,
      plan: this.v('plan') as NombrePlan,
      periodicidad: this.v('periodicidad') as Periodicidad,
    };
    const id = this.perfil().idPerfil;
    this.guardar(errores,
      () => this.completando()
        ? this.api.completarPerfilCliente(id, solicitud)
        : this.api.modificarPerfilCliente(id, solicitud),
      (guardado) => this.exito('cliente', guardado, this.filas(guardado)));
  }

  private filas(guardado: PerfilDetalle): FilaResultado[] {
    const cliente = guardado.cliente!;
    const plan = `${NOMBRE_PLAN[cliente.plan!]} · ${NOMBRE_PERIODICIDAD[cliente.periodicidad!].toLowerCase()}`;
    if (this.completando()) {
      return [
        { etiqueta: 'Plan de hosting', valor: plan },
        { etiqueta: 'Sitio web', valor: cliente.sitios[0]?.nombreDominio ?? '—' },
        { etiqueta: 'Estado del perfil', valor: 'Activo', insignia: true },
      ];
    }
    const etiquetas: [string, string][] = [
      ['nombres', 'Nombres'], ['apellidos', 'Apellidos'], ['correoContacto', 'Correo de contacto'],
      ['telefono', 'Teléfono'], ['direccion', 'Dirección'],
    ];
    const filas: FilaResultado[] = etiquetas.filter(([c]) => this.cambio(c))
      .map(([c, etiqueta]) => ({ etiqueta, valor: c === 'telefono' ? (guardado.datos?.telefono ?? this.v(c)) : this.v(c) }));
    if (this.cambio('plan') || this.cambio('periodicidad')) {
      filas.push({ etiqueta: 'Plan de hosting', valor: plan });
    }
    return filas;
  }
}
