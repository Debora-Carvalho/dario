import api from '../config/api';

import type {
    ApiDailyMission,
    ApiMissionCategory,
    ApiMissionStatus,
    DailyMission,
    MissionCategory,
    MissionStatus,
} from '../types/missions.types';

import { CATEGORY_ILLUSTRATIONS } from '../features/missions/data/dailyMissions';

const CATEGORY_MAP: Record<ApiMissionCategory, MissionCategory> = {
    EXERCICIO: 'exercise',
    AUTOCUIDADO: 'selfcare',
    ALIMENTACAO: 'nutrition',
    HIDRATACAO: 'hydration',
};

const STATUS_MAP: Record<ApiMissionStatus, MissionStatus> = {
    PENDENTE: 'pending',
    IGNORADA: 'skipped',
    PARCIALMENTE_REALIZADA: 'partial',
    CONCLUIDA: 'completed',
};

const API_STATUS_MAP: Record<MissionStatus, ApiMissionStatus> = {
    pending: 'PENDENTE',
    skipped: 'IGNORADA',
    partial: 'PARCIALMENTE_REALIZADA',
    completed: 'CONCLUIDA',
};

function mapDailyMission(mission: ApiDailyMission): DailyMission {
    const category = CATEGORY_MAP[mission.categoria];
    const illustration = CATEGORY_ILLUSTRATIONS[category];

    return {
        id: mission.id,
        missionId: mission.missaoId,
        category,
        title: mission.titulo,
        description: mission.descricao,
        xp: mission.xp,
        assignedDate: mission.dataAtribuicao,
        status: STATUS_MAP[mission.status],
        image: illustration.image,
        imageAlt: illustration.imageAlt,
    };
}

export async function getDailyMissions(usuarioId: string): Promise<DailyMission[]> {
    const response = await api.get<ApiDailyMission[]>(`/api/usuarios/${usuarioId}/missoes/hoje`);

    return response.data.map(mapDailyMission);
}

export async function updateDailyMissionStatus(
    usuarioId: string,
    atribuicaoId: number,
    status: MissionStatus
): Promise<DailyMission> {
    const response = await api.patch<ApiDailyMission>(
        `/api/usuarios/${usuarioId}/missoes/${atribuicaoId}/status`,
        {
            status: API_STATUS_MAP[status],
        }
    );

    return mapDailyMission(response.data);
}
