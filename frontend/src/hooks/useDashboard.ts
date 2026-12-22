import { useCallback, useEffect, useState } from 'react';

import useAuth from './useAuth';
import dashboardService from '../services/dashboardService';
import type { DashboardData } from '../types/dashboard.types';

export default function useDashboard() {
    const { usuario, loading: authLoading } = useAuth();
    const usuarioId = usuario?.id;

    const [loadedDashboard, setLoadedDashboard] = useState<{
        usuarioId: string;
        dashboard: DashboardData;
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

        dashboardService
            .buscar(currentUserId)
            .then((resultado) => {
                if (active) {
                    setLoadedDashboard({ usuarioId: currentUserId, dashboard: resultado });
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

    const dashboard =
        usuarioId && loadedDashboard?.usuarioId === usuarioId ? loadedDashboard.dashboard : null;
    const error =
        !authLoading && !usuarioId
            ? 'Não foi possível identificar o usuário autenticado.'
            : usuarioId && requestError?.usuarioId === usuarioId
              ? requestError.message
              : null;
    const loading = authLoading || (!!usuarioId && (requestLoading || (!dashboard && !error)));

    return { dashboard, loading, error, recarregar };
}
