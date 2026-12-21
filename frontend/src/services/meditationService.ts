import api from '../config/api';
import type { ApiMeditation, MeditationSession } from '../types/meditation.types';

function mapMeditation(meditation: ApiMeditation): MeditationSession {
    return {
        id: meditation.id,
        title: meditation.titulo,
        description: meditation.descricao,
        duration: meditation.duracaoMinutos,
        durationLabel: `${meditation.duracaoMinutos} min`,
        instruction: meditation.instrucao,
    };
}

const meditationService = {
    async listarAtivas(): Promise<MeditationSession[]> {
        const response = await api.get<ApiMeditation[]>('/api/meditacoes/ativas');

        return response.data.map(mapMeditation);
    },
};

export default meditationService;
