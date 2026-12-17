export type EventVisibility = 'PUBLIC' | 'PRIVATE';

export type EventCategory =
    'Consulta médica' | 'Exames' | 'Vacinação' | 'Atividade física' | 'Autocuidado' | 'Outro';

export type EventFilter = 'all' | 'campaigns' | 'mine' | 'public';

export interface UserEvent {
    id: string;
    title: string;
    description: string;
    category: EventCategory;
    date: string;
    time: string;
    location: string;
    visibility: EventVisibility;
}

export interface HealthCampaign {
    id: string;
    title: string;
    description: string;
    startDate: string;
    endDate: string;
    category: string;
    ribbonColor: string;
}

export type EventFormData = Omit<UserEvent, 'id'>;
