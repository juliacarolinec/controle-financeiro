package com.julia.controlefinanceiro.mapper;

import com.julia.controlefinanceiro.dto.UsuarioRequestDTO;
import com.julia.controlefinanceiro.dto.UsuarioResponseDTO;
import com.julia.controlefinanceiro.model.Usuario;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface UsuarioMapper {
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "googleId", ignore = true)
    Usuario toEntity(UsuarioRequestDTO dto);

    UsuarioResponseDTO toDTO(Usuario usuario);
}
