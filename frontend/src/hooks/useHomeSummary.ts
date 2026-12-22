import { useCallback, useEffect, useState } from 'react';

import useAuth from './useAuth';
import homeSummaryService from '../services/homeSummaryService';
import type { HomeSummary } from '../types/home.types';

export default function useHomeSummary() {
    const { usuario, loading: authLoading } = useAuth();
    const usuarioId = usuario?.id;

    const [loadedSummary, setLoadedSummary] = useState<{
        usuarioId: string;
        summary: HomeSummary;
    } | null>(null);
    const [requestError, setRequestError] = useState<{
        usuarioId: string;
        message: string;
    } | null>(null);
    const [requestLoading, setRequestLoading] = useState(true);
    const [reloadKey, setReloadKey] = useState(0);

    const recarregar = useCallback(() => {
        setRequestLoading(true);
        setReloadKey((current) => current + 1);
    }, []);

    useEffect(() => {
        if (authLoading || !usuarioId) {
            return;
        }

        const currentUserId = usuarioId;
        let active = true;

        homeSummaryService
            .buscar(currentUserId)
            .then((resultado) => {
                if (active) {
                    setLoadedSummary({ usuarioId: currentUserId, summary: resultado });
                    setRequestError(null);
                }
            })
            .catch(() => {
                if (active) {
                    setRequestError({
                        usuarioId: currentUserId,
                        message: 'Não foi possível carregar seus resultados.',
                    });
                }
            })
            .finally(() => {
                if (active) {
                    setRequestLoading(false);
                }
            });

        return () => {
            active = false;
        };
    }, [usuarioId, authLoading, reloadKey]);

    const summary =
        usuarioId && loadedSummary?.usuarioId === usuarioId ? loadedSummary.summary : null;
    const error =
        !authLoading && !usuarioId
            ? 'Não foi possível identificar o usuário autenticado.'
            : usuarioId && requestError?.usuarioId === usuarioId
              ? requestError.message
              : null;
    const loading =
        authLoading || (!!usuarioId && (requestLoading || (!summary && !error)));

    return { summary, loading, error, recarregar };
}
