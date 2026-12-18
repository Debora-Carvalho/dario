package br.com.dario.service;

import br.com.dario.dto.campanha.AtualizarCampanhaParcialRequest;
import br.com.dario.dto.campanha.AtualizarCampanhaRequest;
import br.com.dario.dto.campanha.CampanhaResponse;
import br.com.dario.dto.campanha.CriarCampanhaRequest;
import br.com.dario.exception.RecursoNaoEncontradoException;
import br.com.dario.model.Campanha;
import br.com.dario.repository.CampanhaRepository;
import java.time.DateTimeException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class CampanhaService {

  private final CampanhaRepository campanhaRepository;

  public CampanhaService(CampanhaRepository campanhaRepository) {
    this.campanhaRepository = campanhaRepository;
  }

  public CampanhaResponse criar(CriarCampanhaRequest request) {
    validarPeriodo(
        request.getRecorrente(),
        request.getMesInicio(),
        request.getDiaInicio(),
        request.getMesFim(),
        request.getDiaFim(),
        request.getDataInicio(),
        request.getDataFim());

    Campanha campanha =
        new Campanha(
            request.getTitulo(),
            request.getDescricao(),
            request.getCategoria(),
            request.getRecorrente(),
            request.getMesInicio(),
            request.getDiaInicio(),
            request.getMesFim(),
            request.getDiaFim(),
            request.getDataInicio(),
            request.getDataFim(),
            request.getCorFaixa());

    return toResponse(campanhaRepository.save(campanha));
  }

  @Transactional(readOnly = true)
  public List<CampanhaResponse> listarTodas() {
    return campanhaRepository.findAll().stream()
        .filter(campanha -> Boolean.TRUE.equals(campanha.getAtiva()))
        .map(this::toResponse)
        .toList();
  }

  @Transactional(readOnly = true)
  public List<CampanhaResponse> listarAtivas() {
    return campanhaRepository.findByAtivaTrue().stream().map(this::toResponse).toList();
  }

  @Transactional(readOnly = true)
  public List<CampanhaResponse> listarPorCategoria(String categoria) {
    return campanhaRepository.findByAtivaTrueAndCategoria(categoria).stream()
        .map(this::toResponse)
        .toList();
  }

  @Transactional(readOnly = true)
  public CampanhaResponse buscarPorId(Integer id) {
    return toResponse(buscarAtiva(id));
  }

  @Transactional(readOnly = true)
  public List<CampanhaResponse> listarPorPeriodo(LocalDate inicio, LocalDate fim) {

    validarConsultaPeriodo(inicio, fim);

    List<Campanha> campanhas = new ArrayList<>();

    campanhas.addAll(
        campanhaRepository
            .findByAtivaTrueAndRecorrenteFalseAndDataInicioLessThanEqualAndDataFimGreaterThanEqual(
                fim, inicio));

    campanhaRepository.findByAtivaTrueAndRecorrenteTrue().stream()
        .filter(campanha -> ocorreNoPeriodo(campanha, inicio, fim))
        .forEach(campanhas::add);

    return campanhas.stream().map(this::toResponse).toList();
  }

  public CampanhaResponse atualizar(Integer id, AtualizarCampanhaRequest request) {

    Campanha campanha = buscarAtiva(id);

    validarPeriodo(
        request.getRecorrente(),
        request.getMesInicio(),
        request.getDiaInicio(),
        request.getMesFim(),
        request.getDiaFim(),
        request.getDataInicio(),
        request.getDataFim());

    campanha.setTitulo(request.getTitulo());
    campanha.setDescricao(request.getDescricao());
    campanha.setCategoria(request.getCategoria());
    campanha.setRecorrente(request.getRecorrente());
    campanha.setMesInicio(request.getMesInicio());
    campanha.setDiaInicio(request.getDiaInicio());
    campanha.setMesFim(request.getMesFim());
    campanha.setDiaFim(request.getDiaFim());
    campanha.setDataInicio(request.getDataInicio());
    campanha.setDataFim(request.getDataFim());
    campanha.setCorFaixa(request.getCorFaixa());

    return toResponse(campanhaRepository.save(campanha));
  }

  public CampanhaResponse atualizarParcialmente(
      Integer id, AtualizarCampanhaParcialRequest request) {

    Campanha campanha = buscarAtiva(id);

    if (request.getTitulo() != null) {
      campanha.setTitulo(request.getTitulo());
    }

    if (request.getDescricao() != null) {
      campanha.setDescricao(request.getDescricao());
    }

    if (request.getCategoria() != null) {
      campanha.setCategoria(request.getCategoria());
    }

    if (request.getCorFaixa() != null) {
      campanha.setCorFaixa(request.getCorFaixa());
    }

    if (request.getRecorrente() != null
        && !request.getRecorrente().equals(campanha.getRecorrente())) {

      campanha.setRecorrente(request.getRecorrente());

      if (Boolean.TRUE.equals(request.getRecorrente())) {
        campanha.setDataInicio(null);
        campanha.setDataFim(null);
      } else {
        campanha.setMesInicio(null);
        campanha.setDiaInicio(null);
        campanha.setMesFim(null);
        campanha.setDiaFim(null);
      }
    }

    if (request.getMesInicio() != null) {
      campanha.setMesInicio(request.getMesInicio());
    }

    if (request.getDiaInicio() != null) {
      campanha.setDiaInicio(request.getDiaInicio());
    }

    if (request.getMesFim() != null) {
      campanha.setMesFim(request.getMesFim());
    }

    if (request.getDiaFim() != null) {
      campanha.setDiaFim(request.getDiaFim());
    }

    if (request.getDataInicio() != null) {
      campanha.setDataInicio(request.getDataInicio());
    }

    if (request.getDataFim() != null) {
      campanha.setDataFim(request.getDataFim());
    }

    validarPeriodo(
        campanha.getRecorrente(),
        campanha.getMesInicio(),
        campanha.getDiaInicio(),
        campanha.getMesFim(),
        campanha.getDiaFim(),
        campanha.getDataInicio(),
        campanha.getDataFim());

    return toResponse(campanhaRepository.save(campanha));
  }

  public void excluir(Integer id) {
    Campanha campanha = buscarAtiva(id);
    campanha.setAtiva(false);
    campanhaRepository.save(campanha);
  }

  private Campanha buscarAtiva(Integer id) {
    Campanha campanha =
        campanhaRepository
            .findById(id)
            .orElseThrow(() -> new RecursoNaoEncontradoException("Campanha não encontrada."));

    if (!Boolean.TRUE.equals(campanha.getAtiva())) {
      throw new RecursoNaoEncontradoException("Campanha não encontrada.");
    }

    return campanha;
  }

  private void validarPeriodo(
      Boolean recorrente,
      Integer mesInicio,
      Integer diaInicio,
      Integer mesFim,
      Integer diaFim,
      LocalDate dataInicio,
      LocalDate dataFim) {

    if (recorrente == null) {
      throw new IllegalArgumentException("Informe se a campanha é recorrente.");
    }

    if (recorrente) {
      if (mesInicio == null
          || diaInicio == null
          || mesFim == null
          || diaFim == null
          || dataInicio != null
          || dataFim != null) {
        throw new IllegalArgumentException(
            "Campanhas recorrentes devem informar os meses e dias de início e término, "
                + "sem preencher datas específicas.");
      }

      try {
        LocalDate.of(2000, mesInicio, diaInicio);
        LocalDate.of(2000, mesFim, diaFim);
      } catch (DateTimeException exception) {
        throw new IllegalArgumentException(
            "A data de início ou término da recorrência é inválida.");
      }

    } else {
      if (mesInicio != null
          || diaInicio != null
          || mesFim != null
          || diaFim != null
          || dataInicio == null
          || dataFim == null) {
        throw new IllegalArgumentException(
            "Campanhas não recorrentes devem informar as datas de início e término, "
                + "sem preencher os campos de recorrência.");
      }

      if (dataInicio.isAfter(dataFim)) {
        throw new IllegalArgumentException(
            "A data de início não pode ser posterior à data de término.");
      }
    }
  }

  private boolean ocorreNoPeriodo(Campanha campanha, LocalDate inicio, LocalDate fim) {

    for (int ano = inicio.getYear() - 1; ano <= fim.getYear(); ano++) {

      try {
        LocalDate inicioRecorrencia =
            LocalDate.of(ano, campanha.getMesInicio(), campanha.getDiaInicio());

        int anoFim = ano;

        if (campanha.getMesFim() < campanha.getMesInicio()
            || (campanha.getMesFim().equals(campanha.getMesInicio())
                && campanha.getDiaFim() < campanha.getDiaInicio())) {
          anoFim++;
        }

        LocalDate fimRecorrencia = LocalDate.of(anoFim, campanha.getMesFim(), campanha.getDiaFim());

        boolean sobrepoe = !inicioRecorrencia.isAfter(fim) && !fimRecorrencia.isBefore(inicio);

        if (sobrepoe) {
          return true;
        }

      } catch (DateTimeException exception) {
        // Uma ocorrência anual pode não existir em determinado ano,
        // como 29 de fevereiro em anos não bissextos.
      }
    }

    return false;
  }

  private void validarConsultaPeriodo(LocalDate inicio, LocalDate fim) {
    if (inicio == null || fim == null || inicio.isAfter(fim)) {
      throw new IllegalArgumentException("O período informado é inválido.");
    }
  }

  private CampanhaResponse toResponse(Campanha campanha) {
    return new CampanhaResponse(
        campanha.getId(),
        campanha.getTitulo(),
        campanha.getDescricao(),
        campanha.getCategoria(),
        campanha.getRecorrente(),
        campanha.getMesInicio(),
        campanha.getDiaInicio(),
        campanha.getMesFim(),
        campanha.getDiaFim(),
        campanha.getDataInicio(),
        campanha.getDataFim(),
        campanha.getCorFaixa(),
        campanha.getAtiva());
  }
}
