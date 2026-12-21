import api from '../config/api';

import type { ConteudoEducativo, RespostaEducativa, SessaoEducativa } from '../types/chat.types';

const educationalChatService = {
    async listarConteudos(): Promise<ConteudoEducativo[]> {
        const response = await api.get<ConteudoEducativo[]>('/api/educacao/conteudos/ativos');

        return response.data;
    },

    async iniciarSessao(conteudoId: number): Promise<SessaoEducativa> {
        const response = await api.post<SessaoEducativa>('/api/educacao/sessoes', { conteudoId });

        return response.data;
    },

    async buscarSessao(sessaoId: number): Promise<SessaoEducativa> {
        const response = await api.get<SessaoEducativa>(`/api/educacao/sessoes/${sessaoId}`);

        return response.data;
    },

    async registrarResposta(
        sessaoId: number,
        etapaId: number,
        opcaoId: number
    ): Promise<RespostaEducativa> {
        const response = await api.post<RespostaEducativa>(
            `/api/educacao/sessoes/${sessaoId}/respostas`,
            { etapaId, opcaoId }
        );

        return response.data;
    },

    async avancarMensagem(sessaoId: number): Promise<SessaoEducativa> {
        const response = await api.post<SessaoEducativa>(
            `/api/educacao/sessoes/${sessaoId}/avancar`
        );

        return response.data;
    },
};

export default educationalChatService;
