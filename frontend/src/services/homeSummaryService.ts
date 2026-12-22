import api from '../config/api';
import type { HomeSummary } from '../types/home.types';

const homeSummaryService = {
    async buscar(usuarioId: string): Promise<HomeSummary> {
        const response = await api.get<HomeSummary>(`/api/usuarios/${usuarioId}/resumo`);
        return response.data;
    },
};

export default homeSummaryService;
