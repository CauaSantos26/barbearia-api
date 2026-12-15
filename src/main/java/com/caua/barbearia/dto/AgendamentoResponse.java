package com.caua.barbearia.dto;

import com.caua.barbearia.model.StatusAgendamento;

import java.time.LocalDateTime;

public record AgendamentoResponse(Long id, LocalDateTime inicio, LocalDateTime fim, StatusAgendamento status) {
}
