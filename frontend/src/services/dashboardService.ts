import api from '../config/api';
import type { DashboardData } from '../types/dashboard.types';

const dashboardService = {
    async buscar(usuarioId: string): Promise<DashboardData> {
        const response = await api.get<DashboardData>(`/api/usuarios/${usuarioId}/painel`);
        return response.data;
    },
};

export default dashboardService;
