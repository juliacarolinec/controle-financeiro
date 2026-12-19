package com.julia.controlefinanceiro.mapper;

import com.julia.controlefinanceiro.dto.CategoriaResponseDTO;
import com.julia.controlefinanceiro.dto.TransacaoRequestDTO;
import com.julia.controlefinanceiro.dto.TransacaoResponseDTO;
import com.julia.controlefinanceiro.model.Categoria;
import com.julia.controlefinanceiro.model.Transacao;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface TransacaoMapper {

    @Mapping(
            target = "categoria", ignore = true
    )
    @Mapping(target = "usuario", ignore = true)
    Transacao toEntity(TransacaoRequestDTO dto);
    TransacaoResponseDTO toDTO(Transacao transacao);
    CategoriaResponseDTO toDTO(Categoria categoria);
}
