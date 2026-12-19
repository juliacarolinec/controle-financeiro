package com.julia.controlefinanceiro.repository;

import com.julia.controlefinanceiro.model.Tipo;
import com.julia.controlefinanceiro.model.Transacao;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface TransacaoRepository extends JpaRepository<Transacao, Long> {
    List<Transacao> findByUsuarioIdAndTipo(UUID usuarioId, Tipo tipo);
    List<Transacao> findByUsuarioIdAndData(UUID usuarioId, LocalDate data);
    List<Transacao> findByUsuarioIdAndDataBetween(UUID usuarioId, LocalDate inicio, LocalDate fim);
    Page<Transacao> findByUsuarioIdAndTipoAndDataBetween(
            UUID usuarioId,
            Tipo tipo,
            LocalDate inicio,
            LocalDate fim,
            Pageable pageable
    );
    boolean existsByCategoriaId(Long categoriaId);
    List<Transacao> findByUsuarioIdAndCategoriaId(UUID usuarioId, Long categoriaId);
    Page<Transacao> findByUsuarioId(UUID usuarioId, Pageable pageable);
    Optional<Transacao> findByIdAndUsuarioId(Long id, UUID usuarioId);
}
