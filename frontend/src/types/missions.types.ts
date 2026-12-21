export type ApiMissionCategory = 'EXERCICIO' | 'AUTOCUIDADO' | 'ALIMENTACAO' | 'HIDRATACAO';

export type ApiMissionStatus = 'PENDENTE' | 'IGNORADA' | 'PARCIALMENTE_REALIZADA' | 'CONCLUIDA';

export type MissionCategory = 'exercise' | 'selfcare' | 'nutrition' | 'hydration';

export type MissionStatus = 'pending' | 'skipped' | 'partial' | 'completed';

export interface ApiDailyMission {
    id: number;
    missaoId: number;
    titulo: string;
    descricao: string;
    categoria: ApiMissionCategory;
    xp: number;
    dataAtribuicao: string;
    status: ApiMissionStatus;
}

export interface DailyMission {
    id: number;
    missionId: number;
    category: MissionCategory;
    title: string;
    description: string;
    xp: number;
    assignedDate: string;
    status: MissionStatus;
    image: string;
    imageAlt: string;
}

export interface UpdateMissionStatusRequest {
    status: ApiMissionStatus;
}
