import { useEffect, useRef, useState } from 'react';
import { FiMusic, FiVolume2, FiVolumeX } from 'react-icons/fi';

import { meditationTracks } from '../../data/meditationTracks';

import './MeditationAudioPlayer.css';

interface MeditationAudioPlayerProps {
    isPlaying: boolean;
}

export default function MeditationAudioPlayer({ isPlaying }: MeditationAudioPlayerProps) {
    const audioRef = useRef<HTMLAudioElement>(null);

    const [selectedTrackId, setSelectedTrackId] = useState('none');
    const [volume, setVolume] = useState(0.3);
    const [playbackBlocked, setPlaybackBlocked] = useState(false);

    const selectedTrack = meditationTracks.find((track) => track.id === selectedTrackId);

    useEffect(() => {
        const audio = audioRef.current;

        if (!audio) return;

        audio.volume = volume;
    }, [volume]);

    useEffect(() => {
        const audio = audioRef.current;

        if (!audio) return;

        audio.pause();
        audio.currentTime = 0;
        setPlaybackBlocked(false);

        if (!isPlaying || !selectedTrack) return;

        audio
            .play()
            .then(() => setPlaybackBlocked(false))
            .catch(() => setPlaybackBlocked(true));
    }, [isPlaying, selectedTrack]);

    function handleTrackChange(trackId: string) {
        setSelectedTrackId(trackId);
        setPlaybackBlocked(false);
    }

    function handleManualPlay() {
        const audio = audioRef.current;

        if (!audio) return;

        audio
            .play()
            .then(() => setPlaybackBlocked(false))
            .catch(() => setPlaybackBlocked(true));
    }

    return (
        <div className="meditation-audio-player">
            <audio ref={audioRef} src={selectedTrack?.src} loop preload="none" />

            <div className="meditation-audio-heading">
                <FiMusic />
                <span>Música ambiente</span>
            </div>

            <div className="meditation-audio-selection">
                <label htmlFor="meditation-track">Escolha uma faixa</label>

                <select
                    id="meditation-track"
                    value={selectedTrackId}
                    onChange={(event) => handleTrackChange(event.target.value)}
                >
                    <option value="none">Sem música</option>

                    {meditationTracks.map((track) => (
                        <option key={track.id} value={track.id}>
                            {track.title} — {track.artist}
                        </option>
                    ))}
                </select>
            </div>

            {selectedTrack && (
                <div className="meditation-audio-volume">
                    <label htmlFor="meditation-volume">
                        {volume === 0 ? <FiVolumeX /> : <FiVolume2 />}
                        <span>Volume</span>
                    </label>

                    <input
                        id="meditation-volume"
                        type="range"
                        min="0"
                        max="1"
                        step="0.05"
                        value={volume}
                        onChange={(event) => setVolume(Number(event.target.value))}
                        aria-label="Volume da música ambiente"
                    />
                </div>
            )}

            {playbackBlocked && isPlaying && selectedTrack && (
                <button type="button" className="meditation-audio-retry" onClick={handleManualPlay}>
                    Tocar música
                </button>
            )}
        </div>
    );
}
