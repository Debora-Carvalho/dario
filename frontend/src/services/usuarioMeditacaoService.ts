import api from '../config/api';
import type { UsuarioMeditacaoResponse } from '../types/meditation.types';

const usuarioMeditacaoService = {
    async registrar(usuarioId: string, meditacaoId: number): Promise<UsuarioMeditacaoResponse> {
        const response = await api.post<UsuarioMeditacaoResponse>(
            `/api/usuarios/${usuarioId}/meditacoes`,
            { meditacaoId }
        );

        return response.data;
    },
};

export default usuarioMeditacaoService;
