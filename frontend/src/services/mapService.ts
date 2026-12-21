import api from '../config/api';
import type { MapPlace, MapPlaceApiResponse } from '../types/map.types';

const mapService = {
    async listarLocais(usuarioId: string, raioKm = 5): Promise<MapPlace[]> {
        const response = await api.get<MapPlaceApiResponse[]>(
            `/api/usuarios/${usuarioId}/mapa/locais`,
            {
                params: { raioKm },
            }
        );

        return response.data.map((local) => ({
            id: local.id,
            name: local.nome,
            category: local.categoria,
            type: local.tipo,
            latitude: local.latitude,
            longitude: local.longitude,
            address: local.endereco,
            description: local.descricao,
        }));
    },
};

export default mapService;
