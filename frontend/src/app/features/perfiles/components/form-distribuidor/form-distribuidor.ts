import { Component, computed } from '@angular/core';

import { Icono } from '../../../../shared/components/icono/icono';
import {
  COMISION_CATEGORIA,
  CategoriaDistribuidor,
  Franquicia,
  NOMBRE_CATEGORIA,
  NOMBRE_FRANQUICIA,
  PerfilDetalle,
  UMBRAL_PREMIUM,
} from '../../modelos/perfil';
import { correo, numeroDocumento, numeroTarjeta, obligatorio, reunir, soloLetras, telefono, vencimiento } from '../../validacion';
import { Bloqueado, Campo } from '../comun/campo';
import { CuentaAsociada } from '../comun/cuenta-asociada';
import { FormularioPerfil } from '../comun/formulario-perfil';
import { Opciones } from '../comun/opciones';
import { FilaResultado, ResultadoPerfilModal } from '../comun/resultado-perfil';

/** GDP-05 Completar y GDP-06 Modificar perfil de distribuidor (figuras 59 a 61). */
@Component({
  selector: 'app-form-distribuidor',
  imports: [Bloqueado, Campo, CuentaAsociada, Icono, Opciones, ResultadoPerfilModal],
  templateUrl: './form-distribuidor.html',
})
export class FormDistribuidor extends FormularioPerfil {
  protected readonly franquicias = (Object.keys(NOMBRE_FRANQUICIA) as Franquicia[])
    .map((f) => ({ valor: f as string, nombre: NOMBRE_FRANQUICIA[f] }));
  protected readonly nombreCategoria = NOMBRE_CATEGORIA;
  protected readonly comision = COMISION_CATEGORIA;
  protected readonly umbral = UMBRAL_PREMIUM;

  protected readonly categoriaActual = computed<CategoriaDistribuidor>(
    () => this.perfil().distribuidor?.categoria ?? 'BASICO');

  /** Categoría que tendrá al guardar según los dominios ingresados. */
  protected readonly categoriaNueva = computed<CategoriaDistribuidor>(() => {
    const dominios = Number(this.v('totalDominios'));
    return Number.isFinite(dominios) && dominios > UMBRAL_PREMIUM ? 'PREMIUM' : 'BASICO';
  });

  protected valoresIniciales(perfil: PerfilDetalle): Record<string, string> {
    const d = perfil.datos;
    return {
      razonSocial: perfil.distribuidor?.razonSocial ?? '',
      numeroDocumento: d?.numeroDocumento ?? '',
      representanteLegal: perfil.distribuidor?.representanteLegal ?? '',
      correoContacto: d?.correoContacto ?? '',
      telefono: d?.telefono ?? '',
      ciudad: d?.ciudad ?? '',
      direccion: d?.direccion ?? '',
      totalDominios: String(perfil.distribuidor?.totalDominios ?? 0),
      titular: '',
      franquicia: 'VISA',
      numeroTarjeta: '',
      vencimiento: '',
    };
  }

  /** Escribe la barra de MM/AA sola. */
  protected ponerVencimiento(evento: Event): void {
    const campo = evento.target as HTMLInputElement;
    let digitos = campo.value.replace(/\D/g, '').slice(0, 4);
    if (digitos.length > 2) digitos = `${digitos.slice(0, 2)}/${digitos.slice(2)}`;
    campo.value = digitos;
    this.poner('vencimiento', digitos);
  }

  protected enviar(evento: Event): void {
    evento.preventDefault();
    const dominios = Number(this.v('totalDominios'));
    const errores = reunir({
      'Razón social': obligatorio(this.v('razonSocial')),
      NIT: this.completando() ? numeroDocumento('NIT', this.v('numeroDocumento')) : null,
      'Representante legal': soloLetras(this.v('representanteLegal')),
      'Correo de contacto': correo(this.v('correoContacto')),
      Teléfono: telefono(this.v('telefono')),
      Ciudad: obligatorio(this.v('ciudad')),
      Dirección: obligatorio(this.v('direccion')),
      'Dominios tramitados': !this.completando() && !(Number.isInteger(dominios) && dominios >= 0)
        ? 'Número entero desde 0' : null,
      'Titular de la tarjeta': this.completando() ? obligatorio(this.v('titular')) : null,
      'Número de tarjeta': this.completando()
        ? numeroTarjeta(this.v('franquicia') as Franquicia, this.v('numeroTarjeta')) : null,
      'Fecha de vencimiento': this.completando() ? vencimiento(this.v('vencimiento')) : null,
    });
    const solicitud = {
      datos: { ...this.datos('NIT'), nombres: null, apellidos: null },
      razonSocial: this.v('razonSocial'),
      representanteLegal: this.v('representanteLegal'),
      tarjeta: this.completando()
        ? { titular: this.v('titular'), numero: this.v('numeroTarjeta'),
            franquicia: this.v('franquicia') as Franquicia, fechaExpiracion: this.v('vencimiento') }
        : null,
      totalDominios: this.completando() ? null : dominios,
    };
    const id = this.perfil().idPerfil;
    this.guardar(errores,
      () => this.completando()
        ? this.api.completarPerfilDistribuidor(id, solicitud)
        : this.api.modificarPerfilDistribuidor(id, solicitud),
      (guardado) => this.exito('distribuidor', guardado, this.filas(guardado)));
  }

  private filas(guardado: PerfilDetalle): FilaResultado[] {
    const nueva = guardado.distribuidor!;
    if (this.completando()) {
      const tarjeta = nueva.tarjeta;
      return [
        { etiqueta: 'Categoría', valor: NOMBRE_CATEGORIA[nueva.categoria] },
        { etiqueta: 'Comisión', valor: `${nueva.porcentajeComision} %` },
        { etiqueta: 'Tarjeta asociada', valor: tarjeta ? `${tarjeta.franquicia} •••• ${tarjeta.ultimosDigitos}` : '—' },
      ];
    }
    const etiquetas: [string, string][] = [
      ['razonSocial', 'Razón social'], ['representanteLegal', 'Representante legal'],
      ['correoContacto', 'Correo de contacto'], ['telefono', 'Teléfono'], ['ciudad', 'Ciudad'],
      ['direccion', 'Dirección'], ['totalDominios', 'Dominios tramitados'],
    ];
    const filas: FilaResultado[] = etiquetas.filter(([c]) => this.cambio(c))
      .map(([c, etiqueta]) => ({ etiqueta, valor: c === 'telefono' ? (guardado.datos?.telefono ?? this.v(c)) : this.v(c) }));
    const antes = this.categoriaActual();
    if (antes !== nueva.categoria) {
      filas.push(
        { etiqueta: 'Categoría', valor: `${NOMBRE_CATEGORIA[antes]} → ${NOMBRE_CATEGORIA[nueva.categoria]}` },
        { etiqueta: 'Comisión', valor: `${COMISION_CATEGORIA[antes]} % → ${nueva.porcentajeComision} %` },
      );
    }
    return filas;
  }
}
