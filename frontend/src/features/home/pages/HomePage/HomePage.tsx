import { useEffect, useState } from 'react';
import type { IconType } from 'react-icons';
import {
    FiActivity,
    FiAlertCircle,
    FiBattery,
    FiCheckCircle,
    FiChevronRight,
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
    FiX,
    FiZap,
} from 'react-icons/fi';

import useDocumentTitle from '../../../../hooks/useDocumentTitle';
import Mascot from '../../../../components/ui/Mascot/Mascot';
import './HomePage.css';

interface Feeling {
    label: string;
    icon: IconType;
}

const feelings: Feeling[] = [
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

const missions = [
    {
        title: 'Beba água regularmente',
        description: 'Lembre-se de se hidratar durante o dia.',
        xp: 20,
    },
    {
        title: 'Faça uma pausa para respirar',
        description: 'Reserve alguns minutos para você.',
        xp: 30,
    },
    {
        title: 'Movimente seu corpo',
        description: 'Uma pequena caminhada já conta!',
        xp: 40,
    },
];

function getGreeting() {
    const hour = new Date().getHours();

    if (hour >= 5 && hour < 12) return 'Bom dia';
    if (hour >= 12 && hour < 18) return 'Boa tarde';

    return 'Boa noite';
}

export default function HomePage() {
    useDocumentTitle('Início');

    // Nome provisório: futuramente será recebido pelos dados do usuário autenticado.
    const userName: string | null = null;

    const [selectedFeeling, setSelectedFeeling] = useState<Feeling | null>(null);
    const [draftFeeling, setDraftFeeling] = useState<Feeling | null>(null);
    const [isFeelingModalOpen, setIsFeelingModalOpen] = useState(false);

    const greeting = getGreeting();

    const openFeelingModal = () => {
        setDraftFeeling(selectedFeeling);
        setIsFeelingModalOpen(true);
    };

    const closeFeelingModal = () => {
        setIsFeelingModalOpen(false);
    };

    const confirmFeeling = () => {
        if (!draftFeeling) return;

        setSelectedFeeling(draftFeeling);
        closeFeelingModal();
    };

    useEffect(() => {
        if (!isFeelingModalOpen) return;

        const handleEscape = (event: KeyboardEvent) => {
            if (event.key === 'Escape') {
                setIsFeelingModalOpen(false);
            }
        };

        document.addEventListener('keydown', handleEscape);

        return () => {
            document.removeEventListener('keydown', handleEscape);
        };
    }, [isFeelingModalOpen]);

    const FeelingIcon = selectedFeeling?.icon ?? FiSmile;

    return (
        <section className="home-page">
            <div className="home-layout">
                {/* COLUNA ESQUERDA */}
                <aside className="home-left-column">
                    <header className="home-greeting">
                        <h1>
                            {greeting}
                            {userName ? `, ${userName}` : ''}!
                        </h1>

                        <p>Que bom ter você por aqui. Vamos cuidar um pouquinho de você hoje?</p>
                    </header>

                    <button
                        type="button"
                        className="feeling-card"
                        onClick={openFeelingModal}
                        aria-label="Selecionar como você está se sentindo hoje"
                    >
                        <span className="feeling-card-label">Como você está se sentindo hoje?</span>

                        <span className="feeling-card-content">
                            <span className="feeling-card-icon">
                                <FeelingIcon aria-hidden="true" />
                            </span>

                            <span className="feeling-card-text">
                                <strong>
                                    {selectedFeeling?.label ?? 'Escolha como está se sentindo'}
                                </strong>
                                <small>
                                    {selectedFeeling
                                        ? 'Seu sentimento de hoje'
                                        : 'Toque para registrar seu sentimento'}
                                </small>
                            </span>

                            <FiChevronRight className="feeling-card-arrow" />
                        </span>
                    </button>
                </aside>

                {/* COLUNA CENTRAL: MASCOTE */}
                <section className="home-mascot-column" aria-label="Mascote DARIO">
                    <Mascot />

                    <p className="mascot-message">Cada pequeno cuidado faz diferença!</p>
                </section>

                {/* COLUNA DIREITA */}
                <aside className="home-right-column">
                    <section className="home-insights">
                        <div className="home-section-heading">
                            <span className="home-section-icon">
                                <FiActivity aria-hidden="true" />
                            </span>
                            <h2>Seus insights</h2>
                        </div>

                        <p className="home-section-description">
                            Acompanhe suas pequenas conquistas.
                        </p>

                        <div className="insight-item">
                            <span className="insight-icon">
                                <FiZap aria-hidden="true" />
                            </span>
                            <div>
                                <strong>120 XP</strong>
                                <small>Experiência acumulada</small>
                            </div>
                        </div>

                        <div className="insight-item">
                            <span className="insight-icon">
                                <FiCheckCircle aria-hidden="true" />
                            </span>
                            <div>
                                <strong>3 missões</strong>
                                <small>Concluídas nesta semana</small>
                            </div>
                        </div>
                    </section>

                    <section className="home-missions">
                        <div className="home-section-heading">
                            <span className="home-section-icon">
                                <FiStar aria-hidden="true" />
                            </span>
                            <h2>Missões de hoje</h2>
                        </div>

                        <p className="home-section-description">
                            Pequenas atitudes, grandes mudanças.
                        </p>

                        <div className="mission-list">
                            {missions.map((mission, index) => (
                                <article className="mission-item" key={mission.title}>
                                    <span className="mission-number">{index + 1}</span>

                                    <div className="mission-content">
                                        <strong>{mission.title}</strong>
                                        <small>{mission.description}</small>
                                        <span className="mission-xp">+{mission.xp} XP</span>
                                    </div>
                                </article>
                            ))}
                        </div>
                    </section>
                </aside>
            </div>

            {/* MODAL DE SENTIMENTOS */}
            {isFeelingModalOpen && (
                <div className="feeling-modal-overlay">
                    <div
                        className="feeling-modal"
                        role="dialog"
                        aria-modal="true"
                        aria-labelledby="feeling-modal-title"
                    >
                        <button
                            type="button"
                            className="feeling-modal-close"
                            onClick={closeFeelingModal}
                            aria-label="Fechar seleção de sentimentos"
                        >
                            <FiX />
                        </button>

                        <div className="feeling-modal-header">
                            <span className="feeling-modal-decoration">
                                <FiHeart aria-hidden="true" />
                            </span>

                            <h2 id="feeling-modal-title">
                                Nesse momento, como você está se sentindo?
                            </h2>
                        </div>

                        <div className="feelings-grid">
                            {feelings.map((feeling) => {
                                const Icon = feeling.icon;
                                const isSelected = draftFeeling?.label === feeling.label;

                                return (
                                    <button
                                        type="button"
                                        key={feeling.label}
                                        className={`feeling-option ${isSelected ? 'selected' : ''}`}
                                        onClick={() => setDraftFeeling(feeling)}
                                        aria-pressed={isSelected}
                                    >
                                        <Icon aria-hidden="true" />
                                        <span>{feeling.label}</span>
                                    </button>
                                );
                            })}
                        </div>

                        <div className="feeling-modal-actions">
                            <button
                                type="button"
                                className="feeling-cancel-button"
                                onClick={closeFeelingModal}
                            >
                                Cancelar
                            </button>

                            <button
                                type="button"
                                className="feeling-confirm-button"
                                onClick={confirmFeeling}
                                disabled={!draftFeeling}
                            >
                                Confirmar
                            </button>
                        </div>
                    </div>
                </div>
            )}
        </section>
    );
}
