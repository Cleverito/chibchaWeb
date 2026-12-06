import { Location } from '@angular/common';
import { Component, OnInit, computed, inject, input, signal } from '@angular/core';
import { Router } from '@angular/router';

import { leerError } from '../../../../core/modelos/error-respuesta';
import { Icono } from '../../../../shared/components/icono/icono';
import { Modal } from '../../../../shared/components/modal/modal';
import { fechaCorta } from '../../../../shared/util/formato';
import { MiPerfilApiService } from '../../../perfiles/services/mi-perfil-api.service';
import { Errores } from '../../../perfiles/validacion';
import { NOMBRE_NIVEL, Ticket } from '../../modelos/ticket';
import { TicketApiService } from '../../services/ticket-api.service';
import { EstadoTicketInsignia, HistorialTicket } from '../comun/historial-ticket';

type Pestana = 'registrar' | 'mis-tickets';

const MENSAJES: Record<string, string> = {
  'Obligatorio': 'Este campo es obligatorio.',
  'No es uno de tus sitios': 'Elige uno de tus sitios web.',
};

/**
 * Soporte del cliente (figura 25): pestañas TICK-01 Registrar ticket y
 * TICK-02 Mis tickets, con el seguimiento del ticket elegido.
 */
@Component({
  selector: 'app-soporte-cliente',
  imports: [EstadoTicketInsignia, HistorialTicket, Icono, Modal],
  templateUrl: './soporte-cliente.html',
})
export class SoporteCliente implements OnInit {
  private readonly api = inject(TicketApiService);
  private readonly miPerfil = inject(MiPerfilApiService);
  private readonly router = inject(Router);
  private readonly location = inject(Location);

  /** Pestaña inicial según la ruta (/cliente/soporte o /cliente/soporte/mis-tickets). */
  readonly tipo = input<Pestana>('registrar');

  protected readonly pestana = signal<Pestana>('registrar');
  protected readonly sitios = signal<{ idSitio: number; nombreDominio: string }[]>([]);
  protected readonly idSitio = signal<number | null>(null);
  protected readonly asunto = signal('');
  protected readonly descripcion = signal('');
  protected readonly errores = signal<Errores>({});
  protected readonly enviando = signal(false);
  protected readonly registrado = signal<Ticket | null>(null);
  protected readonly falloEnvio = signal<string | null>(null);

  protected readonly tickets = signal<Ticket[] | null>(null);
  protected readonly errorLista = signal<string | null>(null);
  protected readonly idElegido = signal<number | null>(null);
  protected readonly elegido = computed(() => {
    const lista = this.tickets() ?? [];
    return lista.find((t) => t.idTicket === this.idElegido()) ?? lista[0] ?? null;
  });

  protected readonly nivel = NOMBRE_NIVEL;
  protected readonly fechaCorta = fechaCorta;

  ngOnInit(): void {
    this.pestana.set(this.tipo());
    this.desplegarInterfaz();
  }

  private desplegarInterfaz(): void {
    this.miPerfil.consultarPerfil().subscribe({
      next: (p) => {
        const sitios = (p.cliente?.sitios ?? []).map((s) => ({ idSitio: s.idSitio, nombreDominio: s.nombreDominio }));
        this.sitios.set(sitios);
        if (sitios.length > 0) this.idSitio.set(sitios[0].idSitio);
      },
      error: () => this.sitios.set([]),
    });
    this.cargarTickets();
  }

  /** TICK-02. */
  private cargarTickets(seleccionar: number | null = null): void {
    this.api.listarTicketsCliente().subscribe({
      next: (lista) => {
        this.tickets.set(lista);
        if (seleccionar !== null) this.idElegido.set(seleccionar);
      },
      error: (e) => this.errorLista.set(leerError(e).mensaje),
    });
  }

  protected seleccionar(pestana: Pestana): void {
    this.pestana.set(pestana);
    this.location.replaceState(pestana === 'registrar' ? '/cliente/soporte' : '/cliente/soporte/mis-tickets');
  }

  protected leer(evento: Event): string {
    return (evento.target as HTMLInputElement).value;
  }

  protected cambiar(campo: 'asunto' | 'descripcion' | 'sitio', valor: string): void {
    if (campo === 'asunto') this.asunto.set(valor);
    else if (campo === 'descripcion') this.descripcion.set(valor);
    else this.idSitio.set(Number(valor));
    const etiqueta = campo === 'asunto' ? 'Asunto' : campo === 'descripcion' ? 'Descripción' : 'Sitio web afectado';
    const { [etiqueta]: _, ...resto } = this.errores();
    this.errores.set(resto);
  }

  protected error(campo: string): string | null {
    const regla = this.errores()[campo];
    return regla ? (MENSAJES[regla] ?? regla) : null;
  }

  /** TICK-01 "validar formato" y enviar. */
  protected enviarFormulario(evento: Event): void {
    evento.preventDefault();
    if (this.enviando()) return;
    const errores: Errores = {};
    if (!this.idSitio()) errores['Sitio web afectado'] = 'Obligatorio';
    if (!this.asunto().trim()) errores['Asunto'] = 'Obligatorio';
    if (!this.descripcion().trim()) errores['Descripción'] = 'Obligatorio';
    this.errores.set(errores);
    if (Object.keys(errores).length > 0) return;

    this.enviando.set(true);
    this.api.crearTicket(this.idSitio(), this.asunto().trim(), this.descripcion().trim()).subscribe({
      next: (t) => {
        this.enviando.set(false);
        this.registrado.set(t);
      },
      error: (e) => {
        this.enviando.set(false);
        const error = leerError(e);
        const campos = error.datos['campos'] as Errores | undefined;
        if (error.codigo === 'FORMATO_INVALIDO' && campos) this.errores.set(campos);
        else this.falloEnvio.set(error.mensaje);
      },
    });
  }

  /** Después de registrar, muestra el ticket nuevo en Mis tickets. */
  protected verMisTickets(): void {
    const t = this.registrado();
    this.registrado.set(null);
    this.asunto.set('');
    this.descripcion.set('');
    this.seleccionar('mis-tickets');
    this.cargarTickets(t?.idTicket ?? null);
  }

  protected irA(ruta: string): void {
    this.router.navigateByUrl(ruta);
  }
}
