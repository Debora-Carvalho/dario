import { createContext } from 'react';

import type { DailyMission, MissionStatus } from '../types/missions.types';

export interface MissionsContextData {
    missions: DailyMission[];
    loading: boolean;
    updatingMissionId: number | null;
    error: string | null;
    completedCount: number;
    earnedXp: number;
    refreshMissions: () => Promise<void>;
    updateMissionStatus: (atribuicaoId: number, status: MissionStatus) => Promise<void>;
}

export const MissionsContext = createContext<MissionsContextData | undefined>(undefined);
