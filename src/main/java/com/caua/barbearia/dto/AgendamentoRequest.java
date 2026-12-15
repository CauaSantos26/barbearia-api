package com.caua.barbearia.dto;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.time.LocalDateTime;

public record AgendamentoRequest(
        @Positive @NotNull Long clienteId,
        @NotNull Long barbeiroId,
        @NotNull Long servicoId,
        @Future @NotNull LocalDateTime inicio




) {
}
