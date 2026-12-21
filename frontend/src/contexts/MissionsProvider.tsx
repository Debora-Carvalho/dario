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

    const [missions, setMissions] = useState<DailyMission[]>([]);
    const [loading, setLoading] = useState(true);
    const [updatingMissionId, setUpdatingMissionId] = useState<number | null>(null);
    const [error, setError] = useState<string | null>(null);

    const refreshMissions = useCallback(async () => {
        if (!usuario) {
            setMissions([]);
            setError(null);
            setLoading(false);
            return;
        }

        setLoading(true);
        setError(null);

        try {
            const dailyMissions = await getDailyMissions(usuario.id);
            setMissions(dailyMissions);
        } catch {
            setError('Não foi possível carregar suas missões diárias.');
        } finally {
            setLoading(false);
        }
    }, [usuario]);

    useEffect(() => {
        if (authLoading) {
            return;
        }

        if (!usuario) {
            setMissions([]);
            setError(null);
            setLoading(false);
            return;
        }

        let active = true;

        async function loadMissions() {
            setLoading(true);
            setError(null);

            try {
                const dailyMissions = await getDailyMissions(usuario.id);

                if (active) {
                    setMissions(dailyMissions);
                }
            } catch {
                if (active) {
                    setError('Não foi possível carregar suas missões diárias.');
                }
            } finally {
                if (active) {
                    setLoading(false);
                }
            }
        }

        loadMissions();

        return () => {
            active = false;
        };
    }, [usuario, authLoading]);

    const updateMissionStatus = useCallback(
        async (atribuicaoId: number, status: MissionStatus) => {
            if (!usuario) {
                throw new Error('Usuário não autenticado.');
            }

            setUpdatingMissionId(atribuicaoId);
            setError(null);

            try {
                const updatedMission = await updateMissionStatusService(
                    usuario.id,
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
        [usuario]
    );

    const completedCount = useMemo(
        () => missions.filter((mission) => mission.status === 'completed').length,
        [missions]
    );

    const earnedXp = useMemo(
        () =>
            missions
                .filter((mission) => mission.status === 'completed')
                .reduce((total, mission) => total + mission.xp, 0),
        [missions]
    );

    const value = useMemo(
        () => ({
            missions,
            loading: authLoading || loading,
            updatingMissionId,
            error,
            completedCount,
            earnedXp,
            refreshMissions,
            updateMissionStatus,
        }),
        [
            missions,
            authLoading,
            loading,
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
