import { useEffect, useState } from 'react';
import { FiChevronRight, FiSmile } from 'react-icons/fi';

import useDocumentTitle from '../../../../hooks/useDocumentTitle';
import useAuth from '../../../../hooks/useAuth';
import useMissions from '../../../../hooks/useMissions';
import useToast from '../../../../hooks/useToast';
import sentimentoService from '../../../../services/sentimentoService';
import { invalidateDashboardCache } from '../../../../hooks/useDashboard';
import { invalidatePainelSentimentosCache } from '../../../../hooks/usePainelSentimentos';

import Mascot from '../../../../components/ui/Mascot/Mascot';
import FeelingModal from '../../../../components/ui/FeelingModal/FeelingModal';
import { getFeelingById, type Feeling } from '../../../../components/ui/FeelingModal/feelings';

import HomeResults from '../../components/HomeResults/HomeResults';
import HomeMissionSummary from '../../components/HomeMissionSummary/HomeMissionSummary';
import ChatButton from '../../components/ChatButton/ChatButton';

import './HomePage.css';

function getGreeting(): string {
    const hour = new Date().getHours();

    if (hour >= 5 && hour < 12) return 'Bom dia';
    if (hour >= 12 && hour < 18) return 'Boa tarde';

    return 'Boa noite';
}

export default function HomePage() {
    useDocumentTitle('Início');

    const { usuario } = useAuth();
    const { completedCount, loading } = useMissions();
    const { success, error: showError } = useToast();

    const [loadedFeeling, setLoadedFeeling] = useState<{
        usuarioId: string;
        feeling: Feeling | null;
    } | null>(null);
    const [isFeelingModalOpen, setIsFeelingModalOpen] = useState(false);

    useEffect(() => {
        if (!usuario?.id) {
            return;
        }

        let active = true;

        sentimentoService
            .buscarHoje(usuario.id)
            .then((sentimento) => {
                if (active) {
                    setLoadedFeeling({
                        usuarioId: usuario.id,
                        feeling: sentimento ? getFeelingById(sentimento.sentimento) : null,
                    });
                }
            })
            .catch(() => {
                if (active) {
                    setLoadedFeeling({ usuarioId: usuario.id, feeling: null });
                }
            });

        return () => {
            active = false;
        };
    }, [usuario?.id]);

    const selectedFeeling =
        usuario?.id && loadedFeeling?.usuarioId === usuario.id ? loadedFeeling.feeling : null;

    const greeting = getGreeting();
    const userName = usuario?.nome?.trim().split(/\s+/)[0];
    const FeelingIcon = selectedFeeling?.icon ?? FiSmile;

    const mascotStatus =
        completedCount === 4 ? 'complete' : completedCount > 0 ? 'partial' : 'none';

    const openFeelingModal = () => {
        setIsFeelingModalOpen(true);
    };

    const closeFeelingModal = () => {
        setIsFeelingModalOpen(false);
    };

    const handleConfirmFeeling = async (feeling: Feeling) => {
        if (!usuario?.id) {
            showError('Não foi possível identificar o usuário autenticado.');
            throw new Error('Usuário não identificado.');
        }

        try {
            await sentimentoService.cadastrarOuAtualizar(usuario.id, feeling.id);
            setLoadedFeeling({ usuarioId: usuario.id, feeling });
            invalidateDashboardCache(usuario.id);
            invalidatePainelSentimentosCache(usuario.id);
            success('Seu sentimento de hoje foi registrado.', 'Sentimento registrado');
        } catch {
            showError('Não foi possível registrar seu sentimento. Tente novamente.');
            throw new Error('Falha ao registrar sentimento.');
        }
    };

    return (
        <section className="home-page">
            <div className="home-layout">
                <aside className="home-left-column">
                    <header className="home-greeting">
                        <h1>
                            {greeting}
                            {userName ? `, ${userName}` : ''}!
                        </h1>

                        <p>Que bom ter você por aqui. Vamos cuidar um pouquinho de você hoje?</p>
                    </header>

                    <div className="home-action-group">
                        <button
                            type="button"
                            className="feeling-card"
                            onClick={openFeelingModal}
                            aria-label="Selecionar como você está se sentindo hoje"
                            aria-haspopup="dialog"
                        >
                            <span className="feeling-card-label">
                                Como você está se sentindo hoje?
                            </span>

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

                                <FiChevronRight className="feeling-card-arrow" aria-hidden="true" />
                            </span>
                        </button>

                        <ChatButton />
                    </div>
                </aside>

                <section className="home-mascot-column" aria-label="Mascote DARIO">
                    <Mascot status={loading ? 'none' : mascotStatus} />
                </section>

                <aside className="home-right-column">
                    <HomeResults />
                    <HomeMissionSummary />
                </aside>
            </div>

            {isFeelingModalOpen && (
                <FeelingModal
                    selectedFeeling={selectedFeeling}
                    onClose={closeFeelingModal}
                    onConfirm={handleConfirmFeeling}
                />
            )}
        </section>
    );
}
