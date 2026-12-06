import { Component, OnInit, inject, signal } from '@angular/core';

import { leerError } from '../../../../core/modelos/error-respuesta';
import { Modal } from '../../../../shared/components/modal/modal';
import { numero } from '../../../../shared/util/formato';
import { NOMBRE_CATEGORIA } from '../../../perfiles/modelos/perfil';
import { ChequesGenerados, ComisionesPeriodo } from '../../modelos/comision';
import { ComisionApiService } from '../../services/comision-api.service';

const MESES = ['enero', 'febrero', 'marzo', 'abril', 'mayo', 'junio', 'julio', 'agosto',
  'septiembre', 'octubre', 'noviembre', 'diciembre'];

interface Periodo {
  valor: string;
  nombre: string;
}

/** Los últimos 12 meses ya cerrados, del más reciente al más antiguo ("2026-11", "Noviembre de 2026"). */
function periodosCerrados(hoy = new Date()): Periodo[] {
  const lista: Periodo[] = [];
  for (let i = 1; i <= 12; i++) {
    const f = new Date(hoy.getFullYear(), hoy.getMonth() - i, 1);
    const mes = MESES[f.getMonth()];
    lista.push({
      valor: `${f.getFullYear()}-${String(f.getMonth() + 1).padStart(2, '0')}`,
      nombre: `${mes[0].toUpperCase()}${mes.slice(1)} de ${f.getFullYear()}`,
    });
  }
  return lista;
}

/**
 * COM-01 Generar cheques de pago de comisiones, con COM-02 (figuras 47 a 49).
 * El empleado elige un mes cerrado, consulta las comisiones pendientes y
 * genera un cheque por distribuidor.
 */
@Component({
  selector: 'app-comisiones',
  imports: [Modal],
  templateUrl: './comisiones.html',
})
export class Comisiones implements OnInit {
  private readonly api = inject(ComisionApiService);

  protected readonly periodos = periodosCerrados();
  protected readonly periodo = signal(this.periodos[0].valor);
  protected readonly consulta = signal<ComisionesPeriodo | null>(null);
  protected readonly consultando = signal(false);
  protected readonly generando = signal(false);
  protected readonly generados = signal<ChequesGenerados | null>(null);
  /** Nombre del periodo sin comisiones pendientes (figura 49). */
  protected readonly sinComisiones = signal<string | null>(null);
  protected readonly falloEnvio = signal<string | null>(null);

  protected readonly categoria = NOMBRE_CATEGORIA;
  protected readonly numero = numero;

  ngOnInit(): void {
    this.desplegarInterfaz();
  }

  /** Muestra las comisiones del último mes cerrado al abrir la pantalla. */
  private desplegarInterfaz(): void {
    this.consultar(false);
  }

  protected leer(evento: Event): string {
    return (evento.target as HTMLSelectElement).value;
  }

  protected elegirPeriodo(valor: string): void {
    this.periodo.set(valor);
  }

  /** "Consultar comisiones". Si no hay ninguna, muestra la ventana de la figura 49. */
  protected consultar(avisarSiVacio = true): void {
    if (this.consultando()) return;
    this.consultando.set(true);
    this.api.consultarComisiones(this.periodo()).subscribe({
      next: (c) => {
        this.consultando.set(false);
        // Sin comisiones: al consultar se muestra solo la ventana (figura 49); al abrir la pantalla, un aviso.
        const vacia = c.comisiones.length === 0;
        this.consulta.set(vacia && avisarSiVacio ? null : c);
        if (vacia && avisarSiVacio) this.sinComisiones.set(c.nombrePeriodo);
      },
      error: (e) => {
        this.consultando.set(false);
        this.consulta.set(null);
        this.falloEnvio.set(leerError(e).mensaje);
      },
    });
  }

  protected generarCheques(): void {
    const c = this.consulta();
    if (!c || c.cantidadPendientes === 0 || this.generando()) return;
    this.generando.set(true);
    this.api.generarChequesPeriodo(c.periodo).subscribe({
      next: (r) => {
        this.generando.set(false);
        this.generados.set(r);
      },
      error: (e) => {
        this.generando.set(false);
        const error = leerError(e);
        if (error.codigo === 'SIN_COMISIONES') this.sinComisiones.set(String(error.datos['nombrePeriodo'] ?? c.nombrePeriodo));
        else this.falloEnvio.set(error.mensaje);
      },
    });
  }

  /** Al cerrar "Cheques generados" la tabla muestra las comisiones ya pagadas. */
  protected cerrarGenerados(): void {
    this.generados.set(null);
    this.consultar(false);
  }

  protected porcentaje(valor: number): string {
    return `${Math.round(valor)} %`;
  }
}
