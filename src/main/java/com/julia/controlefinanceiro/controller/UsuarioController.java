package com.julia.controlefinanceiro.controller;

import com.julia.controlefinanceiro.dto.UsuarioRequestDTO;
import com.julia.controlefinanceiro.mapper.UsuarioMapper;
import com.julia.controlefinanceiro.service.UsuarioService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("usuarios")
@RequiredArgsConstructor
public class UsuarioController {
    private final UsuarioService service;
    private final UsuarioMapper mapper;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public void salvar(@RequestBody @Valid UsuarioRequestDTO dto) {

        var usuario = mapper.toEntity(dto);

        service.salvar(usuario);
    }
}
