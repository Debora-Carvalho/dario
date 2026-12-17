import type {
    EventCategory,
    EventFormData,
    HealthCampaign,
    UserEvent,
} from '../types/events.types';

export const STORAGE_KEY = 'dario-user-events';

export const categories: EventCategory[] = [
    'Consulta médica',
    'Exames',
    'Vacinação',
    'Atividade física',
    'Autocuidado',
    'Outro',
];

export const campaigns: HealthCampaign[] = [
    {
        id: 'janeiro-branco',
        title: 'Janeiro Branco',
        description: 'Campanha de conscientização sobre saúde mental e emocional.',
        startDate: '2027-01-01',
        endDate: '2027-01-31',
        category: 'Saúde mental',
        ribbonColor: '#A78BC2',
    },
    {
        id: 'fevereiro-roxo-laranja',
        title: 'Fevereiro Roxo e Laranja',
        description: 'Conscientização sobre lúpus, fibromialgia, Alzheimer e leucemia.',
        startDate: '2027-02-01',
        endDate: '2027-02-28',
        category: 'Conscientização',
        ribbonColor: '#A66CC2',
    },
    {
        id: 'marco-azul-marinho',
        title: 'Março Azul-Marinho',
        description: 'Campanha de conscientização sobre a prevenção do câncer colorretal.',
        startDate: '2027-03-01',
        endDate: '2027-03-31',
        category: 'Prevenção',
        ribbonColor: '#315B91',
    },
];

export const weekdays = ['Seg', 'Ter', 'Qua', 'Qui', 'Sex', 'Sáb', 'Dom'];

export function getLocalDateString(date: Date): string {
    const year = date.getFullYear();
    const month = String(date.getMonth() + 1).padStart(2, '0');
    const day = String(date.getDate()).padStart(2, '0');

    return `${year}-${month}-${day}`;
}

export function parseDate(date: string): Date {
    const [year, month, day] = date.split('-').map(Number);

    return new Date(year, month - 1, day);
}

export function formatDate(date: string): string {
    return parseDate(date).toLocaleDateString('pt-BR', {
        day: '2-digit',
        month: 'long',
        year: 'numeric',
    });
}

export function formatMonth(date: Date): string {
    return date.toLocaleDateString('pt-BR', {
        month: 'long',
        year: 'numeric',
    });
}

export function getInitialEvents(): UserEvent[] {
    try {
        const savedEvents = localStorage.getItem(STORAGE_KEY);

        if (!savedEvents) {
            return [];
        }

        const parsedEvents: unknown = JSON.parse(savedEvents);

        return Array.isArray(parsedEvents) ? (parsedEvents as UserEvent[]) : [];
    } catch {
        return [];
    }
}

export function getEmptyForm(date: string): EventFormData {
    return {
        title: '',
        description: '',
        category: 'Outro',
        date,
        time: '',
        location: '',
        visibility: 'PRIVATE',
    };
}
