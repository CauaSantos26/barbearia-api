package com.caua.barbearia.repository;

import com.caua.barbearia.model.Agendamento;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;

public interface AgendamentoRepository extends JpaRepository<Agendamento, Long> {
    @Query("""
        select count(a) > 0
        from Agendamento a
        where a.barbeiro.id = :barbeiroId
          and a.status <> com.caua.barbearia.model.StatusAgendamento.CANCELADO
          and a.inicio < :fim
          and a.fim  > :inicio
        """)
    boolean existeConflito(@Param("barbeiroId")Long barbeiroId,
                           @Param("inicio") LocalDateTime inicio,
                           @Param("fim") LocalDateTime fim);

}
