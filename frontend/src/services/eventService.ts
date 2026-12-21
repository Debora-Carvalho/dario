import api from '../config/api';
import type {
    ApiEvent,
    CreateEventRequest,
    EventCategory,
    UpdateEventRequest,
} from '../types/events.types';

const eventService = {
    async listarProprios(usuarioId: string): Promise<ApiEvent[]> {
        const response = await api.get<ApiEvent[]>(`/api/usuarios/${usuarioId}/eventos`);
        return response.data;
    },

    async listarPublicos(usuarioId: string): Promise<ApiEvent[]> {
        const response = await api.get<ApiEvent[]>(`/api/usuarios/${usuarioId}/eventos/publicos`);
        return response.data;
    },

    async listarPorPeriodo(usuarioId: string, inicio: string, fim: string): Promise<ApiEvent[]> {
        const response = await api.get<ApiEvent[]>(`/api/usuarios/${usuarioId}/eventos/periodo`, {
            params: { inicio, fim },
        });
        return response.data;
    },

    async listarPorCategoria(usuarioId: string, categoria: EventCategory): Promise<ApiEvent[]> {
        const response = await api.get<ApiEvent[]>(
            `/api/usuarios/${usuarioId}/eventos/categoria/${categoria}`
        );
        return response.data;
    },

    async criar(usuarioId: string, dados: CreateEventRequest): Promise<ApiEvent> {
        const response = await api.post<ApiEvent>(`/api/usuarios/${usuarioId}/eventos`, dados);
        return response.data;
    },

    async atualizar(
        usuarioId: string,
        eventoId: number,
        dados: UpdateEventRequest
    ): Promise<ApiEvent> {
        const response = await api.put<ApiEvent>(
            `/api/usuarios/${usuarioId}/eventos/${eventoId}`,
            dados
        );
        return response.data;
    },

    async excluir(usuarioId: string, eventoId: number): Promise<void> {
        await api.delete(`/api/usuarios/${usuarioId}/eventos/${eventoId}`);
    },
};

export default eventService;
