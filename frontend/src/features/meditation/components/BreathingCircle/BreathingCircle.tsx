import './BreathingCircle.css';

export type BreathingPhase = 'inhale' | 'hold' | 'exhale';

interface BreathingCircleProps {
    instruction: string;
    phase: BreathingPhase;
    phaseDuration: number;
    isPaused: boolean;
    isReady: boolean;
}

export default function BreathingCircle({
    instruction,
    phase,
    phaseDuration,
    isPaused,
    isReady,
}: BreathingCircleProps) {
    return (
        <div
            className={`breathing-circle-container ${isPaused ? 'paused' : ''}`}
            aria-live="polite"
            aria-atomic="true"
        >
            <div
                className={`breathing-circle ${phase}`}
                style={
                    {
                        '--phase-duration': `${phaseDuration}ms`,
                    } as React.CSSProperties
                }
                aria-label={instruction}
            >
                <div className="breathing-circle-inner">
                    <span className="breathing-circle-instruction">
                        {isReady ? 'Prepare-se' : isPaused ? 'Pausado' : instruction}
                    </span>
                </div>
            </div>
        </div>
    );
}
