import { useEffect, useMemo, useState } from 'react';
import { FiHelpCircle, FiX } from 'react-icons/fi';

import usePainelSentimentos from '../../../../hooks/usePainelSentimentos';
import { getFeelingById, type Feeling } from '../../../../components/ui/FeelingModal/feelings';
import { useTheme } from '../../../../hooks/useTheme';
import type { SentimentoResponse, SentimentoResumo } from '../../../../types/sentimento.types';

import lovingDoodleLight from '../../../../assets/illustrations/light/LovingDoodle.svg';
import lovingDoodleDark from '../../../../assets/illustrations/dark/LovingDoodle.svg';

import './FeelingResults.css';

interface SelectedDay {
    date: string;
    registro: SentimentoResponse | null;
}

function formatMonth(value: string): string {
    const [year, month] = value.split('-').map(Number);
    return new Intl.DateTimeFormat('pt-BR', {
        month: 'long',
        year: 'numeric',
    }).format(new Date(year, month - 1, 1));
}

function formatDate(value: string): string {
    const [year, month, day] = value.split('-').map(Number);
    return new Intl.DateTimeFormat('pt-BR', {
        weekday: 'long',
        day: '2-digit',
        month: 'long',
        year: 'numeric',
    }).format(new Date(year, month - 1, day));
}

function FeelingCard({ title, summary }: { title: string; summary: SentimentoResumo | null }) {
    if (!summary) {
        return (
            <article className="feeling-summary-card">
                <span className="feeling-summary-icon">
                    <FiHelpCircle aria-hidden="true" />
                </span>
                <div>
                    <span>{title}</span>
                    <strong>Nenhum registro</strong>
                    <small>Este mês ainda não possui sentimentos registrados.</small>
                </div>
            </article>
        );
    }

    const feeling = getFeelingById(summary.sentimento);
    const FeelingIcon = feeling.icon;

    return (
        <article className="feeling-summary-card">
            <span className="feeling-summary-icon">
                <FeelingIcon aria-hidden="true" />
            </span>
            <div>
                <span>{title}</span>
                <strong>{summary.label}</strong>
                <small>
                    {summary.quantidade} {summary.quantidade === 1 ? 'registro' : 'registros'}
                </small>
            </div>
        </article>
    );
}

export default function FeelingResults() {
    const { painel, loading, error, recarregar } = usePainelSentimentos();
    const { theme } = useTheme();
    const [selectedDay, setSelectedDay] = useState<SelectedDay | null>(null);

    useEffect(() => {
        if (!selectedDay) return;

        const handleEscape = (event: KeyboardEvent) => {
            if (event.key === 'Escape') {
                setSelectedDay(null);
            }
        };

        document.addEventListener('keydown', handleEscape);
        return () => document.removeEventListener('keydown', handleEscape);
    }, [selectedDay]);

    const { year, month, daysInMonth } = useMemo(() => {
        if (!painel) {
            return { year: 0, month: 0, daysInMonth: 0 };
        }

        const [yearValue, monthValue] = painel.mes.split('-').map(Number);
        return {
            year: yearValue,
            month: monthValue,
            daysInMonth: new Date(yearValue, monthValue, 0).getDate(),
        };
    }, [painel]);

    const registrosPorDia = useMemo(() => {
        const registros = new Map<string, SentimentoResponse>();

        painel?.registros.forEach((registro) => {
            registros.set(registro.dataRegistro, registro);
        });

        return registros;
    }, [painel]);

    const openDay = (day: number) => {
        if (!painel) return;

        const date = `${painel.mes}-${String(day).padStart(2, '0')}`;
        setSelectedDay({
            date,
            registro: registrosPorDia.get(date) ?? null,
        });
    };

    const selectedFeeling: Feeling | null = selectedDay?.registro
        ? getFeelingById(selectedDay.registro.sentimento)
        : null;
    const SelectedFeelingIcon = selectedFeeling?.icon;

    return (
        <section className="feeling-results" aria-label="Resumo dos sentimentos">
            <header className="dashboard-chart-heading feeling-results-heading">
                <div>
                    <h2>Sentimentos registrados</h2>
                    <p>{painel ? formatMonth(painel.mes) : 'Histórico do mês atual'}</p>
                </div>
            </header>

            {loading && (
                <div className="feeling-results-loading" role="status" aria-live="polite">
                    Carregando seus sentimentos...
                </div>
            )}

            {error && (
                <div className="dashboard-error" role="alert">
                    <span>{error}</span>
                    <button type="button" onClick={recarregar}>
                        Tentar novamente
                    </button>
                </div>
            )}

            {painel && !error && (
                <>
                    <div className="feeling-results-layout">
                        <div className="feeling-results-content">
                            <div className="feeling-summary-grid">
                                <FeelingCard
                                    title="Sentimento mais registrado"
                                    summary={painel.maisRegistrado}
                                />
                                <FeelingCard
                                    title="Sentimento menos registrado"
                                    summary={painel.menosRegistrado}
                                />
                            </div>

                            <div className="feeling-calendar">
                                <div className="feeling-calendar-toolbar">
                                    <div className="feeling-weekdays" aria-hidden="true">
                                        {['D', 'S', 'T', 'Q', 'Q', 'S', 'S'].map((label, index) => (
                                            <span key={`${label}-${index}`}>{label}</span>
                                        ))}
                                    </div>
                                </div>

                                <div className="feeling-calendar-grid">
                                    {Array.from({
                                        length: new Date(year, month - 1, 1).getDay(),
                                    }).map((_, index) => (
                                        <span
                                            key={`empty-${index}`}
                                            className="feeling-day empty"
                                            aria-hidden="true"
                                        />
                                    ))}

                                    {Array.from(
                                        { length: daysInMonth },
                                        (_, index) => index + 1
                                    ).map((day) => {
                                        const date = `${painel.mes}-${String(day).padStart(2, '0')}`;
                                        const registro = registrosPorDia.get(date);

                                        const className = registro
                                            ? `feeling-day ${registro.tipo.toLowerCase()}`
                                            : 'feeling-day none';

                                        return (
                                            <button
                                                key={date}
                                                type="button"
                                                className={className}
                                                onClick={() => openDay(day)}
                                                aria-label={
                                                    registro
                                                        ? `${day}: ${registro.label}, ${
                                                              registro.tipo === 'POSITIVO'
                                                                  ? 'positivo'
                                                                  : registro.tipo === 'NEGATIVO'
                                                                    ? 'negativo'
                                                                    : 'neutro'
                                                          }`
                                                        : `${day}: nenhum sentimento registrado`
                                                }
                                            >
                                                <span>{day}</span>
                                            </button>
                                        );
                                    })}
                                </div>

                                <div
                                    className="feeling-calendar-legend"
                                    aria-label="Legenda dos sentimentos"
                                >
                                    <span>
                                        <i className="positive" aria-hidden="true" />
                                        Positivo
                                    </span>
                                    <span>
                                        <i className="negative" aria-hidden="true" />
                                        Negativo
                                    </span>
                                </div>
                            </div>
                        </div>

                        <div className="feeling-results-illustration">
                            <img
                                src={theme === 'light' ? lovingDoodleLight : lovingDoodleDark}
                                alt="Ilustração representando carinho e bem-estar"
                            />
                        </div>
                    </div>
                </>
            )}

            {selectedDay && (
                <div
                    className="feeling-day-modal-overlay"
                    onClick={() => setSelectedDay(null)}
                    role="presentation"
                >
                    <div
                        className="feeling-day-modal"
                        role="dialog"
                        aria-modal="true"
                        aria-label={`Sentimento do dia ${formatDate(selectedDay.date)}`}
                        onClick={(event) => event.stopPropagation()}
                    >
                        <button
                            type="button"
                            className="feeling-day-modal-close"
                            onClick={() => setSelectedDay(null)}
                            aria-label="Fechar detalhes do sentimento"
                        >
                            <FiX aria-hidden="true" />
                        </button>

                        {selectedFeeling ? (
                            <>
                                <span
                                    className={`feeling-day-modal-icon ${selectedDay.registro?.tipo.toLowerCase()}`}
                                >
                                    {SelectedFeelingIcon && (
                                        <SelectedFeelingIcon aria-hidden="true" />
                                    )}
                                </span>
                                <strong>{selectedFeeling.label}</strong>
                                <span className="feeling-day-modal-type">
                                    {selectedDay.registro?.tipo === 'POSITIVO'
                                        ? 'Sentimento positivo'
                                        : selectedDay.registro?.tipo === 'NEGATIVO'
                                          ? 'Sentimento negativo'
                                          : 'Sentimento neutro'}
                                </span>
                            </>
                        ) : (
                            <>
                                <span className="feeling-day-modal-icon none">
                                    <FiHelpCircle aria-hidden="true" />
                                </span>
                                <strong>Sem registro</strong>
                                <span className="feeling-day-modal-type">Não registrado</span>
                            </>
                        )}

                        <time dateTime={selectedDay.date}>{formatDate(selectedDay.date)}</time>
                    </div>
                </div>
            )}
        </section>
    );
}
