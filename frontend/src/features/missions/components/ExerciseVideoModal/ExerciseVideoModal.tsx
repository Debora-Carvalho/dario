import { useEffect } from 'react';
import { FiExternalLink, FiX } from 'react-icons/fi';

import type { Exercise } from '../../../../types/exercise.types';

import './ExerciseVideoModal.css';

interface ExerciseVideoModalProps {
    exercise: Exercise | null;
    onClose: () => void;
}

function getYouTubeVideoId(url: string): string | null {
    try {
        const parsedUrl = new URL(url);
        const hostname = parsedUrl.hostname.replace(/^www\./, '');

        let videoId: string | null = null;

        if (hostname === 'youtu.be') {
            videoId = parsedUrl.pathname.split('/')[1] ?? null;
        }

        if (hostname === 'youtube.com' || hostname === 'm.youtube.com') {
            if (parsedUrl.pathname === '/watch') {
                videoId = parsedUrl.searchParams.get('v');
            } else if (
                parsedUrl.pathname.startsWith('/embed/') ||
                parsedUrl.pathname.startsWith('/shorts/')
            ) {
                videoId = parsedUrl.pathname.split('/')[2] ?? null;
            }
        }

        return videoId && /^[a-zA-Z0-9_-]{11}$/.test(videoId) ? videoId : null;
    } catch {
        return null;
    }
}

export default function ExerciseVideoModal({ exercise, onClose }: ExerciseVideoModalProps) {
    useEffect(() => {
        if (!exercise) return;

        function handleKeyDown(event: KeyboardEvent) {
            if (event.key === 'Escape') {
                onClose();
            }
        }

        document.addEventListener('keydown', handleKeyDown);

        return () => {
            document.removeEventListener('keydown', handleKeyDown);
        };
    }, [exercise, onClose]);

    if (!exercise) return null;

    const videoId = getYouTubeVideoId(exercise.videoUrl);

    return (
        <div
            className="exercise-video-overlay"
            onClick={(event) => {
                if (event.target === event.currentTarget) {
                    onClose();
                }
            }}
        >
            <section
                className="exercise-video-modal"
                role="dialog"
                aria-modal="true"
                aria-labelledby="exercise-video-title"
            >
                <div className="exercise-video-modal-header">
                    <div>
                        <span>Demonstração do exercício</span>
                        <h2 id="exercise-video-title">{exercise.title}</h2>
                    </div>

                    <button
                        type="button"
                        className="exercise-video-close"
                        onClick={onClose}
                        aria-label="Fechar demonstração"
                    >
                        <FiX aria-hidden="true" />
                    </button>
                </div>

                {videoId ? (
                    <div className="exercise-video-frame">
                        <iframe
                            src={`https://www.youtube-nocookie.com/embed/${videoId}`}
                            title={`Demonstração: ${exercise.title}`}
                            allow="accelerometer; autoplay; clipboard-write; encrypted-media; gyroscope; picture-in-picture; web-share"
                            referrerPolicy="strict-origin-when-cross-origin"
                            allowFullScreen
                        />
                    </div>
                ) : (
                    <div className="exercise-video-unavailable">
                        <p>Não foi possível carregar a demonstração incorporada.</p>
                    </div>
                )}

                <div className="exercise-video-modal-footer">
                    <p>Acompanhe a demonstração e respeite os limites do seu corpo.</p>

                    <a href={exercise.videoUrl} target="_blank" rel="noopener noreferrer">
                        Abrir no YouTube
                        <FiExternalLink aria-hidden="true" />
                    </a>
                </div>
            </section>
        </div>
    );
}
