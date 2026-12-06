package com.chibchaweb.soporte.repository;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.chibchaweb.soporte.domain.EstadoTicket;
import com.chibchaweb.soporte.domain.Ticket;

public interface TicketRepository extends JpaRepository<Ticket, Long> {

    List<Ticket> findAllByOrderByFechaCreacionDesc();

    @Query("select t from Ticket t where t.cliente.idPerfil = :idCliente order by t.fechaCreacion desc")
    List<Ticket> buscarPorCliente(@Param("idCliente") Long idPerfilCliente);

    long countByEstadoAndFechaCierreGreaterThanEqual(EstadoTicket estado, LocalDateTime desde);
}
