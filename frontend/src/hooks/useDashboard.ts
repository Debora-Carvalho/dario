import { useCallback, useEffect, useState } from 'react';

import useAuth from './useAuth';
import dashboardService from '../services/dashboardService';
import type { DashboardData } from '../types/dashboard.types';

const dashboardCache = new Map<string, { dashboard: DashboardData; updatedAt: number }>();
const CACHE_TTL_MS = 5 * 60 * 1000;

export function invalidateDashboardCache(usuarioId?: string) {
    if (usuarioId) {
        dashboardCache.delete(usuarioId);
        return;
    }

    dashboardCache.clear();
}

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
        const cached = dashboardCache.get(currentUserId);
        const cacheStillValid = cached && Date.now() - cached.updatedAt < CACHE_TTL_MS;

        if (cacheStillValid) {
            return () => {
                active = false;
            };
        }

        dashboardService
            .buscar(currentUserId)
            .then((resultado) => {
                if (active) {
                    dashboardCache.set(currentUserId, {
                        dashboard: resultado,
                        updatedAt: Date.now(),
                    });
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

    const cachedDashboard = usuarioId ? dashboardCache.get(usuarioId)?.dashboard : undefined;
    const dashboard =
        usuarioId && cachedDashboard
            ? cachedDashboard
            : usuarioId && loadedDashboard?.usuarioId === usuarioId
              ? loadedDashboard.dashboard
              : null;
    const error =
        !authLoading && !usuarioId
            ? 'Não foi possível identificar o usuário autenticado.'
            : usuarioId && requestError?.usuarioId === usuarioId
              ? requestError.message
              : null;
    const loading =
        authLoading ||
        (!!usuarioId && !cachedDashboard && (requestLoading || (!dashboard && !error)));

    return { dashboard, loading, error, recarregar };
}
