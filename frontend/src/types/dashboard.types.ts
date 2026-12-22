import type { HomeSummary } from './home.types';

export type ActivityCategory =
    'AUTOCUIDADO' | 'EXERCICIOS' | 'HIDRATACAO' | 'MEDITACAO' | 'ALIMENTACAO';

export interface MonthlyActivity {
    mes: string;
    quantidade: number;
}

export interface ActivityCategoryTotal {
    categoria: ActivityCategory;
    quantidade: number;
}

export interface DashboardData {
    indicadores: HomeSummary;
    evolucaoAtividades: MonthlyActivity[];
    distribuicaoAtividades: ActivityCategoryTotal[];
}
