import { useEffect, useRef, useState } from 'react';

import type { BreathingPhase } from '../features/meditation/components/BreathingCircle/BreathingCircle';

interface BreathingPhaseConfig {
    duration: number;
    instruction: string;
    nextPhase: BreathingPhase;
}

const breathingPhases: Record<BreathingPhase, BreathingPhaseConfig> = {
    inhale: {
        duration: 4000,
        instruction: 'Inspire',
        nextPhase: 'hold',
    },
    hold: {
        duration: 2000,
        instruction: 'Segure suavemente',
        nextPhase: 'exhale',
    },
    exhale: {
        duration: 6000,
        instruction: 'Expire',
        nextPhase: 'inhale',
    },
};

export default function useBreathingCycle(isPaused: boolean) {
    const [phase, setPhase] = useState<BreathingPhase>('inhale');

    const timeoutRef = useRef<ReturnType<typeof setTimeout> | null>(null);
    const remainingRef = useRef(breathingPhases.inhale.duration);
    const previousPhaseRef = useRef<BreathingPhase>('inhale');

    useEffect(() => {
        if (previousPhaseRef.current !== phase) {
            remainingRef.current = breathingPhases[phase].duration;
            previousPhaseRef.current = phase;
        }

        if (isPaused) {
            return;
        }

        const startedAt = Date.now();

        timeoutRef.current = setTimeout(() => {
            setPhase(breathingPhases[phase].nextPhase);
        }, remainingRef.current);

        return () => {
            if (timeoutRef.current) {
                clearTimeout(timeoutRef.current);
            }

            const elapsed = Date.now() - startedAt;

            remainingRef.current = Math.max(0, remainingRef.current - elapsed);
        };
    }, [phase, isPaused]);

    return {
        phase,
        instruction: breathingPhases[phase].instruction,
        phaseDuration: breathingPhases[phase].duration,
    };
}
