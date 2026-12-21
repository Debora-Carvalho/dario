import { useCallback, useEffect, useState } from 'react';

import campaignService from '../services/campaignService';
import eventService from '../services/eventService';

import type {
    ApiEvent,
    EventCategoryLabel,
    HealthCampaign,
    UserEvent,
} from '../types/events.types';

import { categories } from '../features/events/data/eventsData';

function mapEvent(event: ApiEvent, usuarioId: string): UserEvent {
    const category = categories.find((item) => item.value === event.categoria);

    return {
        id: event.id,
        userId: event.usuarioId,
        title: event.titulo,
        description: event.descricao,
        category: category?.label ?? ('Outro' as EventCategoryLabel),
        categoryValue: event.categoria,
        date: event.data,
        time: event.horario?.slice(0, 5) ?? '',
        location: event.localEvento,
        visibility: event.visibilidade,
        isOwner: event.usuarioId === usuarioId,
    };
}

export default function useEvents(usuarioId: string | undefined, inicio: string, fim: string) {
    const [events, setEvents] = useState<UserEvent[]>([]);
    const [campaigns, setCampaigns] = useState<HealthCampaign[]>([]);
    const [loading, setLoading] = useState(true);
    const [error, setError] = useState<string | null>(null);

    const carregar = useCallback(async () => {
        if (!usuarioId) {
            setEvents([]);
            setCampaigns([]);
            setLoading(false);
            return;
        }

        setLoading(true);
        setError(null);

        try {
            const [proprios, publicos, campanhas] = await Promise.all([
                eventService.listarProprios(usuarioId),
                eventService.listarPublicos(usuarioId),
                campaignService.listarPorPeriodo(inicio, fim),
            ]);

            const eventosMapeados = new Map<number, UserEvent>();

            [...proprios, ...publicos].forEach((event) => {
                eventosMapeados.set(event.id, mapEvent(event, usuarioId));
            });

            setEvents(
                Array.from(eventosMapeados.values()).sort((a, b) => {
                    const comparison = a.date.localeCompare(b.date);
                    return comparison !== 0 ? comparison : a.time.localeCompare(b.time);
                })
            );

            setCampaigns(campanhas);
        } catch {
            setError('Não foi possível carregar os eventos e campanhas.');
        } finally {
            setLoading(false);
        }
    }, [usuarioId, inicio, fim]);

    useEffect(() => {
        let active = true;

        async function carregarDados() {
            if (!usuarioId) {
                setEvents([]);
                setCampaigns([]);
                setLoading(false);
                return;
            }

            setLoading(true);
            setError(null);

            try {
                const [proprios, publicos, campanhas] = await Promise.all([
                    eventService.listarProprios(usuarioId),
                    eventService.listarPublicos(usuarioId),
                    campaignService.listarPorPeriodo(inicio, fim),
                ]);

                if (!active) {
                    return;
                }

                const eventosMapeados = new Map<number, UserEvent>();

                [...proprios, ...publicos].forEach((event) => {
                    eventosMapeados.set(event.id, mapEvent(event, usuarioId));
                });

                setEvents(
                    Array.from(eventosMapeados.values()).sort((a, b) => {
                        const comparison = a.date.localeCompare(b.date);
                        return comparison !== 0 ? comparison : a.time.localeCompare(b.time);
                    })
                );

                setCampaigns(campanhas);
            } catch {
                if (active) {
                    setError('Não foi possível carregar os eventos e campanhas.');
                }
            } finally {
                if (active) {
                    setLoading(false);
                }
            }
        }

        void carregarDados();

        return () => {
            active = false;
        };
    }, [usuarioId, inicio, fim]);

    return {
        events,
        campaigns,
        loading,
        error,
        recarregar: carregar,
    };
}
