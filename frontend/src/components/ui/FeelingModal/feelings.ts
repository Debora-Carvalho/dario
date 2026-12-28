import type { IconType } from 'react-icons';

import {
    FiActivity,
    FiAlertCircle,
    FiBattery,
    FiCloud,
    FiFrown,
    FiHeart,
    FiHelpCircle,
    FiMeh,
    FiShield,
    FiSmile,
    FiStar,
    FiSun,
    FiThermometer,
    FiUser,
    FiZap,
} from 'react-icons/fi';

export interface Feeling {
    id:
        | 'FELIZ'
        | 'TRISTE'
        | 'COM_RAIVA'
        | 'ANSIOSO'
        | 'AGRADECIDO'
        | 'DOENTE'
        | 'MEDROSO'
        | 'CALMO'
        | 'CORAJOSO'
        | 'CONFIANTE'
        | 'CANSADO'
        | 'ANIMADO'
        | 'SOZINHO'
        | 'CONFUSO'
        | 'TRANQUILO'
        | 'INDIFERENTE';
    label: string;
    icon: IconType;
    type: 'POSITIVO' | 'NEGATIVO' | 'NEUTRO';
}

export const feelings: Feeling[] = [
    { id: 'FELIZ', label: 'Feliz', icon: FiSmile, type: 'POSITIVO' },
    { id: 'TRISTE', label: 'Triste', icon: FiFrown, type: 'NEGATIVO' },
    { id: 'COM_RAIVA', label: 'Com raiva', icon: FiAlertCircle, type: 'NEGATIVO' },
    { id: 'ANSIOSO', label: 'Ansioso', icon: FiActivity, type: 'NEGATIVO' },
    { id: 'AGRADECIDO', label: 'Agradecido', icon: FiHeart, type: 'POSITIVO' },
    { id: 'DOENTE', label: 'Doente', icon: FiThermometer, type: 'NEGATIVO' },
    { id: 'MEDROSO', label: 'Medroso', icon: FiShield, type: 'NEGATIVO' },
    { id: 'CALMO', label: 'Calmo', icon: FiCloud, type: 'POSITIVO' },
    { id: 'CORAJOSO', label: 'Corajoso', icon: FiShield, type: 'POSITIVO' },
    { id: 'CONFIANTE', label: 'Confiante', icon: FiStar, type: 'POSITIVO' },
    { id: 'CANSADO', label: 'Cansado', icon: FiBattery, type: 'NEGATIVO' },
    { id: 'ANIMADO', label: 'Animado', icon: FiZap, type: 'POSITIVO' },
    { id: 'SOZINHO', label: 'Sozinho', icon: FiUser, type: 'NEGATIVO' },
    { id: 'CONFUSO', label: 'Confuso', icon: FiHelpCircle, type: 'NEGATIVO' },
    { id: 'TRANQUILO', label: 'Tranquilo', icon: FiSun, type: 'POSITIVO' },
    { id: 'INDIFERENTE', label: 'Indiferente', icon: FiMeh, type: 'NEUTRO' },
];

export function getFeelingById(id: Feeling['id']): Feeling {
    return feelings.find((feeling) => feeling.id === id) ?? feelings[0];
}
