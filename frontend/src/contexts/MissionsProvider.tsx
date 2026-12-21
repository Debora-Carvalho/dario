import { useCallback, useEffect, useMemo, useState, type ReactNode } from 'react';

import useAuth from '../hooks/useAuth';

import {
    getDailyMissions,
    updateDailyMissionStatus as updateMissionStatusService,
} from '../services/missionsService';

import { MissionsContext } from './MissionsContext';

import type { DailyMission, MissionStatus } from '../types/missions.types';

interface MissionsProviderProps {
    children: ReactNode;
}

export function MissionsProvider({ children }: MissionsProviderProps) {
    const { usuario, loading: authLoading } = useAuth();
    const usuarioId = usuario?.id;

    const [missions, setMissions] = useState<DailyMission[]>([]);
    const [loadedUserId, setLoadedUserId] = useState<string | null>(null);
    const [loading, setLoading] = useState(true);
    const [updatingMissionId, setUpdatingMissionId] = useState<number | null>(null);
    const [error, setError] = useState<string | null>(null);

    const refreshMissions = useCallback(async () => {
        if (!usuarioId) {
            setMissions([]);
            setLoadedUserId(null);
            setError(null);
            setLoading(false);
            return;
        }

        setLoading(true);
        setError(null);

        try {
            const dailyMissions = await getDailyMissions(usuarioId);

            setMissions(dailyMissions);
            setLoadedUserId(usuarioId);
        } catch {
            setError('Não foi possível carregar suas missões diárias.');
            setLoadedUserId(usuarioId);
        } finally {
            setLoading(false);
        }
    }, [usuarioId]);

    useEffect(() => {
        if (authLoading || !usuarioId) {
            return;
        }

        const currentUserId = usuarioId;
        let active = true;

        async function loadMissions() {
            try {
                const dailyMissions = await getDailyMissions(currentUserId);

                if (active) {
                    setMissions(dailyMissions);
                    setLoadedUserId(currentUserId);
                    setError(null);
                }
            } catch {
                if (active) {
                    setError('Não foi possível carregar suas missões diárias.');
                    setLoadedUserId(currentUserId);
                }
            } finally {
                if (active) {
                    setLoading(false);
                }
            }
        }

        void loadMissions();

        return () => {
            active = false;
        };
    }, [usuarioId, authLoading]);

    const updateMissionStatus = useCallback(
        async (atribuicaoId: number, status: MissionStatus) => {
            if (!usuarioId) {
                throw new Error('Usuário não autenticado.');
            }

            setUpdatingMissionId(atribuicaoId);
            setError(null);

            try {
                const updatedMission = await updateMissionStatusService(
                    usuarioId,
                    atribuicaoId,
                    status
                );

                setMissions((currentMissions) =>
                    currentMissions.map((mission) =>
                        mission.id === atribuicaoId ? updatedMission : mission
                    )
                );
            } catch {
                setError('Não foi possível atualizar o status da missão.');
                throw new Error('Não foi possível atualizar o status da missão.');
            } finally {
                setUpdatingMissionId(null);
            }
        },
        [usuarioId]
    );

    const visibleMissions = loadedUserId === usuarioId ? missions : [];

    const completedCount = useMemo(
        () => visibleMissions.filter((mission) => mission.status === 'completed').length,
        [visibleMissions]
    );

    const earnedXp = useMemo(
        () =>
            visibleMissions
                .filter((mission) => mission.status === 'completed')
                .reduce((total, mission) => total + mission.xp, 0),
        [visibleMissions]
    );

    const value = useMemo(
        () => ({
            missions: usuarioId ? visibleMissions : [],
            loading: authLoading || (!!usuarioId && (loading || loadedUserId !== usuarioId)),
            updatingMissionId,
            error: usuarioId ? error : null,
            completedCount,
            earnedXp,
            refreshMissions,
            updateMissionStatus,
        }),
        [
            usuarioId,
            visibleMissions,
            authLoading,
            loading,
            loadedUserId,
            updatingMissionId,
            error,
            completedCount,
            earnedXp,
            refreshMissions,
            updateMissionStatus,
        ]
    );

    return <MissionsContext.Provider value={value}>{children}</MissionsContext.Provider>;
}
