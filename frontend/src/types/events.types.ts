export type EventVisibility = 'PUBLICO' | 'PRIVADO';

export type EventCategory =
    | 'CONSULTA_MEDICA'
    | 'EXAMES'
    | 'VACINACAO'
    | 'SAUDE_PREVENTIVA'
    | 'ATIVIDADE_FISICA'
    | 'AUTOCUIDADO'
    | 'BEM_ESTAR'
    | 'OUTRO';

export type EventCategoryLabel =
    | 'Consulta médica'
    | 'Exames'
    | 'Vacinação'
    | 'Saúde preventiva'
    | 'Atividade física'
    | 'Autocuidado'
    | 'Bem-estar'
    | 'Outro';

export type EventFilter = 'all' | 'campaigns' | 'mine' | 'public';

export interface ApiEvent {
    id: number;
    usuarioId: string;
    titulo: string;
    descricao: string;
    categoria: EventCategory;
    data: string;
    horario: string;
    localEvento: string;
    visibilidade: EventVisibility;
    ativo: boolean;
}

export interface UserEvent {
    id: number;
    userId: string;
    title: string;
    description: string;
    category: EventCategoryLabel;
    categoryValue: EventCategory;
    date: string;
    time: string;
    location: string;
    visibility: EventVisibility;
    isOwner: boolean;
}

export interface ApiCampaign {
    id: number;
    titulo: string;
    descricao: string;
    categoria: string;
    recorrente: boolean;
    mesInicio: number | null;
    diaInicio: number | null;
    mesFim: number | null;
    diaFim: number | null;
    dataInicio: string | null;
    dataFim: string | null;
    corFaixa: string;
    ativa: boolean;
}

export interface HealthCampaign {
    id: number;
    title: string;
    description: string;
    startDate: string;
    endDate: string;
    category: string;
    ribbonColor: string;
}

export interface EventFormData {
    title: string;
    description: string;
    category: EventCategory;
    date: string;
    time: string;
    location: string;
    visibility: EventVisibility;
}

export interface CreateEventRequest {
    titulo: string;
    descricao: string;
    categoria: EventCategory;
    data: string;
    horario: string;
    localEvento: string;
    visibilidade: EventVisibility;
}

export type UpdateEventRequest = CreateEventRequest;
