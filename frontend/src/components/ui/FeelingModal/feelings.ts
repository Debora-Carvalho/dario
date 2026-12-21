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
    label: string;
    icon: IconType;
}

export const feelings: Feeling[] = [
    { label: 'Feliz', icon: FiSmile },
    { label: 'Triste', icon: FiFrown },
    { label: 'Com raiva', icon: FiAlertCircle },
    { label: 'Ansioso', icon: FiActivity },
    { label: 'Agradecido', icon: FiHeart },
    { label: 'Doente', icon: FiThermometer },
    { label: 'Medroso', icon: FiShield },
    { label: 'Calmo', icon: FiCloud },
    { label: 'Corajoso', icon: FiShield },
    { label: 'Confiante', icon: FiStar },
    { label: 'Cansado', icon: FiBattery },
    { label: 'Animado', icon: FiZap },
    { label: 'Sozinho', icon: FiUser },
    { label: 'Confuso', icon: FiHelpCircle },
    { label: 'Tranquilo', icon: FiSun },
    { label: 'Indiferente', icon: FiMeh },
];
