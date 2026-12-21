import { useCallback, useEffect, useState } from 'react';
import meditationService from '../services/meditationService';
import type { MeditationSession } from '../types/meditation.types';

export default function useMeditations() {
    const [meditations, setMeditations] = useState<MeditationSession[]>([]);
    const [loading, setLoading] = useState(true);
    const [error, setError] = useState<string | null>(null);

    const carregarMeditacoes = useCallback(async () => {
        try {
            const response = await meditationService.listarAtivas();

            setMeditations(response);
            setError(null);
        } catch {
            setError('Não foi possível carregar as sessões de meditação.');
        } finally {
            setLoading(false);
        }
    }, []);

    const recarregar = useCallback(async () => {
        setLoading(true);
        setError(null);

        await carregarMeditacoes();
    }, [carregarMeditacoes]);

    useEffect(() => {
        void carregarMeditacoes();
    }, [carregarMeditacoes]);

    return {
        meditations,
        loading,
        error,
        recarregar,
    };
}
