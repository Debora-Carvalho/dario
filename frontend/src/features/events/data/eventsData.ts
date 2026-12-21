import type { EventCategory, EventCategoryLabel, EventFormData } from '../../../types/events.types';

export const categories: { value: EventCategory; label: EventCategoryLabel }[] = [
    { value: 'CONSULTA_MEDICA', label: 'Consulta médica' },
    { value: 'EXAMES', label: 'Exames' },
    { value: 'VACINACAO', label: 'Vacinação' },
    { value: 'SAUDE_PREVENTIVA', label: 'Saúde preventiva' },
    { value: 'ATIVIDADE_FISICA', label: 'Atividade física' },
    { value: 'AUTOCUIDADO', label: 'Autocuidado' },
    { value: 'BEM_ESTAR', label: 'Bem-estar' },
    { value: 'OUTRO', label: 'Outro' },
];

export const weekdays = ['Seg', 'Ter', 'Qua', 'Qui', 'Sex', 'Sáb', 'Dom'];

export function getLocalDateString(date: Date): string {
    const year = date.getFullYear();
    const month = String(date.getMonth() + 1).padStart(2, '0');
    const day = String(date.getDate()).padStart(2, '0');

    return `${year}-${month}-${day}`;
}

export function parseDate(date: string): Date {
    return new Date(`${date}T00:00:00`);
}

export function formatDate(date: string): string {
    return parseDate(date).toLocaleDateString('pt-BR', {
        day: 'numeric',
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

export function getEmptyForm(date: string): EventFormData {
    return {
        title: '',
        description: '',
        category: 'OUTRO',
        date,
        time: '09:00',
        location: '',
        visibility: 'PRIVADO',
    };
}
