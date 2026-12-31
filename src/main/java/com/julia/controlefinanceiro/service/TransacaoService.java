package com.julia.controlefinanceiro.service;

import com.julia.controlefinanceiro.dto.SaldoResponseDTO;
import com.julia.controlefinanceiro.dto.TransacaoRequestDTO;
import com.julia.controlefinanceiro.dto.TransacaoResponseDTO;
import com.julia.controlefinanceiro.exception.CategoriaNotFoundException;
import com.julia.controlefinanceiro.exception.TransacaoNotFoundException;
import com.julia.controlefinanceiro.mapper.TransacaoMapper;
import com.julia.controlefinanceiro.model.Categoria;
import com.julia.controlefinanceiro.model.Tipo;
import com.julia.controlefinanceiro.model.Transacao;
import com.julia.controlefinanceiro.model.Usuario;
import com.julia.controlefinanceiro.repository.CategoriaRepository;
import com.julia.controlefinanceiro.repository.TransacaoRepository;
import com.julia.controlefinanceiro.repository.UsuarioRepository;
import com.julia.controlefinanceiro.security.SecurityService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Example;
import org.springframework.data.domain.ExampleMatcher;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

@RequiredArgsConstructor
@Service
public class TransacaoService {

    private final TransacaoRepository repository;
    private final TransacaoMapper mapper;
    private final CategoriaRepository categoriaRepository;
    private final SecurityService securityService;
    private final UsuarioRepository usuarioRepository;

    public Page<TransacaoResponseDTO> listarTransacoes(Pageable pageable) {
        UUID usuarioId = securityService.obterIdUsuarioLogado();
        Page<Transacao> transacoes = repository.findByUsuarioId(usuarioId, pageable);
        return transacoes.map(mapper::toDTO);
    }

    public TransacaoResponseDTO buscarTransacao(Long id) {
        UUID usuarioId = securityService.obterIdUsuarioLogado();
        Transacao transacao = repository.findByIdAndUsuarioId(id, usuarioId).orElseThrow(() -> new TransacaoNotFoundException("Transação não encontrada."));
        return mapper.toDTO(transacao);
    }

    public TransacaoResponseDTO adicionarNovaTransacao(TransacaoRequestDTO novaTransacao) {
        UUID usuarioId = securityService.obterIdUsuarioLogado();
        Usuario usuario = usuarioRepository.getReferenceById(usuarioId);
        Transacao transacao = mapper.toEntity(novaTransacao);
        Categoria categoria = categoriaRepository
                .findById(novaTransacao.getCategoriaId())
                .orElseThrow(() -> new CategoriaNotFoundException("Categoria não encontrada."));
        transacao.setCategoria(categoria);
        transacao.setUsuario(usuario);
        Transacao salva = repository.save(transacao);
        return mapper.toDTO(salva);
    }

    public TransacaoResponseDTO editarTransacao(
            Long id,
            TransacaoRequestDTO transacaoAlterada) {

        UUID usuarioId = securityService.obterIdUsuarioLogado();

        Transacao transacao = repository.findByIdAndUsuarioId(id, usuarioId)
                .orElseThrow(() -> new TransacaoNotFoundException("Transação não encontrada."));
        transacao.setData(transacaoAlterada.getData());
        transacao.setDescricao(transacaoAlterada.getDescricao());
        transacao.setTipo(transacaoAlterada.getTipo());
        transacao.setValor(transacaoAlterada.getValor());

        Categoria categoria = categoriaRepository.findById(transacaoAlterada.getCategoriaId())
                .orElseThrow(() -> new CategoriaNotFoundException("Categoria não encontrada"));

        transacao.setCategoria(categoria);

        Transacao atualizada = repository.save(transacao);

        return mapper.toDTO(atualizada);
    }

    public void deletarTransacao(Long id) {
        UUID usuarioId = securityService.obterIdUsuarioLogado();
        Transacao transacao = repository.findByIdAndUsuarioId(id, usuarioId).orElseThrow(() -> new TransacaoNotFoundException("Transação não encontrada."));
        repository.delete(transacao);
    }

    public List<TransacaoResponseDTO> pesquisarPorTipo(Tipo tipo) {
        UUID usuarioId = securityService.obterIdUsuarioLogado();
        return repository.findByUsuarioIdAndTipo(usuarioId, tipo)
                .stream()
                .map(mapper::toDTO)
                .toList();
    }

    public List<TransacaoResponseDTO> pesquisarPorData(LocalDate data) {
        UUID usuarioId = securityService.obterIdUsuarioLogado();
        return repository.findByUsuarioIdAndData(usuarioId, data)
                .stream()
                .map(mapper::toDTO)
                .toList();
    }

    public List<TransacaoResponseDTO> pesquisarPorPeriodo(LocalDate inicio, LocalDate fim) {
        UUID usuarioId = securityService.obterIdUsuarioLogado();
        if (inicio.isAfter(fim)) {
            throw new IllegalArgumentException(
                    "A data de início não pode ser maior que a data de fim."
            );
        }
        return repository.findByUsuarioIdAndDataBetween(usuarioId, inicio, fim)
                .stream()
                .map(mapper::toDTO)
                .toList();
    }

    public SaldoResponseDTO calcularSaldo() {
        UUID usuarioId = securityService.obterIdUsuarioLogado();
        List<Transacao> receitas = repository.findByUsuarioIdAndTipo(usuarioId, Tipo.RECEITA);
        List<Transacao> despesas = repository.findByUsuarioIdAndTipo(usuarioId, Tipo.DESPESA);
        BigDecimal totalReceitas = BigDecimal.ZERO;
        BigDecimal totalDespesas = BigDecimal.ZERO;

        for (Transacao transacao : receitas) {
            totalReceitas = totalReceitas.add(transacao.getValor());
        }

        for (Transacao transacao : despesas) {
            totalDespesas = totalDespesas.add(transacao.getValor());
        }

        BigDecimal saldo =  totalReceitas.subtract(totalDespesas);

        SaldoResponseDTO response = new SaldoResponseDTO();

        response.setReceitas(totalReceitas);
        response.setDespesas(totalDespesas);
        response.setSaldo(saldo);

        return response;
    }

    public SaldoResponseDTO calcularSaldoPorPeriodo(LocalDate inicio, LocalDate fim) {
        UUID usuarioId = securityService.obterIdUsuarioLogado();
        if (inicio.isAfter(fim)) {
            throw new IllegalArgumentException(
                    "A data de início não pode ser maior que a data de fim."
            );
        }
        List<Transacao> transacoes = repository.findByUsuarioIdAndDataBetween(usuarioId, inicio, fim);
        BigDecimal totalReceitas = BigDecimal.ZERO;
        BigDecimal totalDespesas = BigDecimal.ZERO;

        for (Transacao transacao : transacoes) {
            if (transacao.getTipo() == Tipo.RECEITA) {
                totalReceitas = totalReceitas.add(transacao.getValor());
            }

            if (transacao.getTipo() == Tipo.DESPESA) {
                totalDespesas = totalDespesas.add(transacao.getValor());
            }
        }

        BigDecimal saldo = totalReceitas.subtract(totalDespesas);

        SaldoResponseDTO response = new SaldoResponseDTO();
        response.setReceitas(totalReceitas);
        response.setDespesas(totalDespesas);
        response.setSaldo(saldo);

        return response;
    }

    public Page<TransacaoResponseDTO> pesquisarPorTipoEPeriodo(Tipo tipo,
                                                    LocalDate inicio,
                                                    LocalDate fim,
                                                    Pageable pageable) {
        UUID usuarioId = securityService.obterIdUsuarioLogado();
        if (inicio.isAfter(fim)) {
            throw new IllegalArgumentException(
                    "A data de início não pode ser maior que a data de fim."
            );
        }
        return repository.findByUsuarioIdAndTipoAndDataBetween(
                usuarioId, tipo, inicio, fim, pageable
        ).map(mapper::toDTO);
    }

    public Page<TransacaoResponseDTO> pesquisa (Tipo tipo, String descricao, Pageable pageable){
        UUID usuarioId = securityService.obterIdUsuarioLogado();

        Usuario usuario = new Usuario();
        usuario.setId(usuarioId);

        Transacao transacao = new Transacao();

        transacao.setUsuario(usuario);
        transacao.setTipo(tipo);
        transacao.setDescricao(descricao);

        ExampleMatcher matcher = ExampleMatcher.matching().withIgnoreNullValues().withIgnoreCase().withStringMatcher(ExampleMatcher.StringMatcher.CONTAINING);
        Example<Transacao> transacaoExample = Example.of(transacao, matcher);
        return repository.findAll(transacaoExample, pageable)
                .map(mapper::toDTO);
    }
}