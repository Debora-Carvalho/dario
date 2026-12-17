import type { IconType } from 'react-icons';
import './GenderOptionCard.css';

interface GenderOptionCardProps {
    label: string;
    value: string;
    icon: IconType;
    selected: boolean;
    onClick: (value: string) => void;
}

export default function GenderOptionCard({
    label,
    value,
    icon: Icon,
    selected,
    onClick,
}: GenderOptionCardProps) {
    return (
        <button
            type="button"
            className={`gender-option-card ${selected ? 'selected' : ''}`}
            onClick={() => onClick(value)}
            aria-pressed={selected}
        >
            <span className="gender-option-icon" aria-hidden="true">
                <Icon />
            </span>

            <span className="gender-option-label">{label}</span>
        </button>
    );
}
