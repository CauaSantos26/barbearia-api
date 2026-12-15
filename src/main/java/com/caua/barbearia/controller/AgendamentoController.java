package com.caua.barbearia.controller;

import com.caua.barbearia.dto.AgendamentoRequest;
import com.caua.barbearia.dto.AgendamentoResponse;
import com.caua.barbearia.model.Agendamento;
import com.caua.barbearia.service.AgendamentoService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/agendamentos")
@RequiredArgsConstructor
public class AgendamentoController {

    private final AgendamentoService agendamentoService;

    @PostMapping
    public ResponseEntity<AgendamentoResponse> criar(@RequestBody @Valid AgendamentoRequest request) {
        Agendamento a = agendamentoService.criar(
                request.clienteId(), request.barbeiroId(), request.servicoId(), request.inicio());

        AgendamentoResponse resposta = new AgendamentoResponse(
                a.getId(), a.getInicio(), a.getFim(), a.getStatus());

        return ResponseEntity.status(HttpStatus.CREATED).body(resposta);
    }
}