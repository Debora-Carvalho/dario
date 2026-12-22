package br.com.dario.dto.home;

public record ResumoHomeResponse(
    Long xpTotal, long missoesConcluidas, long diasAtivos, int sequenciaDias) {}
