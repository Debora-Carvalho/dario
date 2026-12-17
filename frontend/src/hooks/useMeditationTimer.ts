import { useEffect, useState } from 'react';

export default function useMeditationTimer(
    durationInMinutes: number,
    isPaused: boolean,
    isStarted: boolean
) {
    const [remainingSeconds, setRemainingSeconds] = useState(durationInMinutes * 60);

    useEffect(() => {
        if (!isStarted || isPaused || remainingSeconds <= 0) {
            return;
        }

        const interval = setInterval(() => {
            setRemainingSeconds((current) => Math.max(0, current - 1));
        }, 1000);

        return () => clearInterval(interval);
    }, [isStarted, isPaused, remainingSeconds]);

    const minutes = Math.floor(remainingSeconds / 60);
    const seconds = remainingSeconds % 60;

    const formattedTime = `${String(minutes).padStart(2, '0')}:${String(seconds).padStart(2, '0')}`;

    return {
        remainingSeconds,
        formattedTime,
        isFinished: remainingSeconds === 0,
    };
}
