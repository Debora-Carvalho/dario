import { useEffect, useState, type CSSProperties, type PointerEvent } from 'react';

import './Mascot.css';

export type MascotStatus = 'complete' | 'partial' | 'none';

interface MascotProps {
    status?: MascotStatus;
}

interface MascotMovement {
    x: number;
    y: number;
}

const INITIAL_MOVEMENT: MascotMovement = { x: 0, y: 0 };

const MESSAGES: Record<MascotStatus, string> = {
    complete: 'Você cumpriu todas as missões de hoje. Agradeço por me manter saudável :)',
    partial: 'Hmm... ainda faltam missões para completar.',
    none: 'Me ajude... complete as lições!',
};

export default function Mascot({ status = 'complete' }: MascotProps) {
    const [movement, setMovement] = useState<MascotMovement>(INITIAL_MOVEMENT);

    const [showThought, setShowThought] = useState(true);

    useEffect(() => {
        let hideTimeout: ReturnType<typeof setTimeout>;

        const initialTimeout = setTimeout(() => {
            setShowThought(false);
        }, 5000);

        const interval = setInterval(() => {
            setShowThought(true);

            hideTimeout = setTimeout(() => {
                setShowThought(false);
            }, 5000);
        }, 14000);

        return () => {
            clearTimeout(initialTimeout);
            clearTimeout(hideTimeout);
            clearInterval(interval);
        };
    }, [status]);

    const handlePointerMove = (event: PointerEvent<HTMLDivElement>) => {
        const bounds = event.currentTarget.getBoundingClientRect();

        const centerX = bounds.left + bounds.width / 2;
        const centerY = bounds.top + bounds.height / 2;

        const clamp = (value: number) => Math.max(-1, Math.min(1, value));

        setMovement({
            x: clamp((event.clientX - centerX) / (bounds.width / 2)),
            y: clamp((event.clientY - centerY) / (bounds.height / 2)),
        });
    };

    const handlePointerLeave = () => {
        setMovement(INITIAL_MOVEMENT);
    };

    const mascotStyle: CSSProperties & {
        '--eye-x': string;
        '--eye-y': string;
        '--body-rotate': string;
        '--body-tilt': string;
    } = {
        '--eye-x': `${movement.x * 11}px`,
        '--eye-y': `${movement.y * 9}px`,
        '--body-rotate': `${movement.x * 2}deg`,
        '--body-tilt': `${movement.y * -2}deg`,
    };

    return (
        <div
            className="mascot-container"
            data-status={status}
            style={mascotStyle}
            onPointerMove={handlePointerMove}
            onPointerLeave={handlePointerLeave}
        >
            {showThought && (
                <div className="mascot-thought" role="status" aria-live="polite">
                    <span>{MESSAGES[status]}</span>
                </div>
            )}

            <div className="mascot-character">
                <svg
                    className="mascot-body-shape"
                    viewBox="0 0 400 430"
                    preserveAspectRatio="xMidYMid meet"
                    aria-hidden="true"
                >
                    <path
                        className="mascot-cloud"
                        d="
                            M 76 374
                            C 40 374 17 350 17 320
                            C 17 290 39 269 69 266
                            C 51 235 72 201 108 201
                            C 129 201 144 213 154 231
                            C 165 204 193 189 222 197
                            C 250 204 266 228 263 253
                            C 296 232 337 246 353 278
                            C 371 315 346 374 300 374
                            Z
                        "
                    />

                    <path
                        className="mascot-head"
                        d="
                            M 200 24
                            C 222 24 241 38 250 59
                            C 273 42 304 49 320 72
                            C 337 95 328 123 316 142
                            C 349 150 368 178 356 207
                            C 346 234 321 248 291 247
                            C 270 276 238 293 200 293
                            C 162 293 130 276 109 247
                            C 79 248 54 234 44 207
                            C 32 178 51 150 84 142
                            C 72 123 63 95 80 72
                            C 96 49 127 42 150 59
                            C 159 38 178 24 200 24
                            Z
                        "
                    />
                </svg>

                <div className="mascot-face">
                    <div className="mascot-eyes">
                        <div className="mascot-eye">
                            <div className="mascot-pupil">
                                <span className="mascot-eye-highlight" />
                            </div>
                        </div>

                        <div className="mascot-eye">
                            <div className="mascot-pupil">
                                <span className="mascot-eye-highlight" />
                            </div>
                        </div>
                    </div>

                    <div className="mascot-mouth" />
                </div>

                <div className="mascot-legs" aria-hidden="true">
                    <span className="mascot-leg mascot-leg-left" />
                    <span className="mascot-leg mascot-leg-right" />
                </div>
            </div>
        </div>
    );
}
