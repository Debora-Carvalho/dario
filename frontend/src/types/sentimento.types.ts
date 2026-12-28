import type { Feeling } from '../components/ui/FeelingModal/feelings';

export type SentimentoId = Feeling['id'];
export type TipoSentimento = 'POSITIVO' | 'NEGATIVO' | 'NEUTRO';

export interface SentimentoResponse {
    id: number;
    sentimento: SentimentoId;
    label: string;
    tipo: TipoSentimento;
    dataRegistro: string;
    atualizadoEm: string;
}

export interface SentimentoResumo {
    sentimento: SentimentoId;
    label: string;
    tipo: TipoSentimento;
    quantidade: number;
}

export interface PainelSentimentos {
    mes: string;
    maisRegistrado: SentimentoResumo | null;
    menosRegistrado: SentimentoResumo | null;
    registros: SentimentoResponse[];
}
