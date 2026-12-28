import api from '../config/api';
import type { SentimentoId } from '../types/sentimento.types';
import type { PainelSentimentos, SentimentoResponse } from '../types/sentimento.types';

const sentimentoService = {
    async buscarHoje(usuarioId: string): Promise<SentimentoResponse | null> {
        const response = await api.get<SentimentoResponse | null>(
            `/api/usuarios/${usuarioId}/sentimentos/hoje`
        );
        return response.status === 204 ? null : response.data;
    },

    async cadastrarOuAtualizar(
        usuarioId: string,
        sentimento: SentimentoId
    ): Promise<SentimentoResponse> {
        const response = await api.put<SentimentoResponse>(
            `/api/usuarios/${usuarioId}/sentimentos/hoje`,
            { sentimento }
        );
        return response.data;
    },

    async buscarPainelMensal(usuarioId: string): Promise<PainelSentimentos> {
        const response = await api.get<PainelSentimentos>(
            `/api/usuarios/${usuarioId}/sentimentos/painel`
        );
        return response.data;
    },
};

export default sentimentoService;
