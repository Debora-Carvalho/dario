package br.com.dario.service;

import br.com.dario.dto.educacao.conteudo.AtualizarConteudoEducativoParcialRequest;
import br.com.dario.dto.educacao.conteudo.AtualizarConteudoEducativoRequest;
import br.com.dario.dto.educacao.conteudo.ConteudoEducativoResponse;
import br.com.dario.dto.educacao.conteudo.CriarConteudoEducativoRequest;
import br.com.dario.exception.RecursoNaoEncontradoException;
import br.com.dario.model.ConteudoEducativo;
import br.com.dario.repository.ConteudoEducativoRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ConteudoEducativoService {

  private final ConteudoEducativoRepository conteudoEducativoRepository;

  @Transactional
  public ConteudoEducativoResponse criar(CriarConteudoEducativoRequest request) {

    ConteudoEducativo conteudo =
        new ConteudoEducativo(
            request.titulo(),
            request.descricao(),
            request.categoria(),
            request.tipo(),
            request.fonte(),
            request.urlFonte());

    ConteudoEducativo salvo = conteudoEducativoRepository.save(conteudo);

    return ConteudoEducativoResponse.fromEntity(salvo);
  }

  public List<ConteudoEducativoResponse> listarTodos() {

    return conteudoEducativoRepository.findAll(Sort.by(Sort.Direction.ASC, "titulo")).stream()
        .map(ConteudoEducativoResponse::fromEntity)
        .toList();
  }

  public List<ConteudoEducativoResponse> listarDisponiveis() {

    return conteudoEducativoRepository.findByDisponivelTrueOrderByTituloAsc().stream()
        .map(ConteudoEducativoResponse::fromEntity)
        .toList();
  }

  public ConteudoEducativoResponse buscarPorId(Integer id) {

    ConteudoEducativo conteudo = buscarEntidadePorId(id);

    return ConteudoEducativoResponse.fromEntity(conteudo);
  }

  @Transactional
  public ConteudoEducativoResponse atualizar(
      Integer id, AtualizarConteudoEducativoRequest request) {

    ConteudoEducativo conteudo = buscarEntidadePorId(id);

    conteudo.setTitulo(request.titulo());
    conteudo.setDescricao(request.descricao());
    conteudo.setCategoria(request.categoria());
    conteudo.setTipo(request.tipo());
    conteudo.setFonte(request.fonte());
    conteudo.setUrlFonte(request.urlFonte());
    conteudo.setDisponivel(request.disponivel());

    ConteudoEducativo atualizado = conteudoEducativoRepository.save(conteudo);

    return ConteudoEducativoResponse.fromEntity(atualizado);
  }

  @Transactional
  public ConteudoEducativoResponse atualizarParcial(
      Integer id, AtualizarConteudoEducativoParcialRequest request) {

    ConteudoEducativo conteudo = buscarEntidadePorId(id);

    if (request.isTituloEnviado()) {
      conteudo.setTitulo(request.getTitulo());
    }

    if (request.isDescricaoEnviada()) {
      conteudo.setDescricao(request.getDescricao());
    }

    if (request.isCategoriaEnviada()) {
      conteudo.setCategoria(request.getCategoria());
    }

    if (request.isTipoEnviado()) {
      conteudo.setTipo(request.getTipo());
    }

    if (request.isFonteEnviada()) {
      conteudo.setFonte(request.getFonte());
    }

    if (request.isUrlFonteEnviada()) {
      conteudo.setUrlFonte(request.getUrlFonte());
    }

    if (request.isDisponivelEnviado()) {
      conteudo.setDisponivel(request.getDisponivel());
    }

    ConteudoEducativo atualizado = conteudoEducativoRepository.save(conteudo);

    return ConteudoEducativoResponse.fromEntity(atualizado);
  }

  @Transactional
  public void excluir(Integer id) {

    ConteudoEducativo conteudo = buscarEntidadePorId(id);

    conteudo.setDisponivel(false);

    conteudoEducativoRepository.save(conteudo);
  }

  private ConteudoEducativo buscarEntidadePorId(Integer id) {

    return conteudoEducativoRepository
        .findById(id)
        .orElseThrow(() -> new RecursoNaoEncontradoException("Conteúdo educativo não encontrado."));
  }
}
