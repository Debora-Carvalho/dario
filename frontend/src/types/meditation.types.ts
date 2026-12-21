export interface ApiMeditation {
    id: number;
    titulo: string;
    descricao: string;
    duracaoMinutos: number;
    instrucao: string;
    ativa: boolean;
}

export interface MeditationSession {
    id: number;
    title: string;
    description: string;
    duration: number;
    durationLabel: string;
    instruction: string;
}

export interface UsuarioMeditacaoResponse {
    id: number;
    meditacaoId: number;
    titulo: string;
    duracaoMinutos: number;
    dataRealizacao: string;
}
