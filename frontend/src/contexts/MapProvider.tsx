import { useCallback, useEffect, useState, type ReactNode } from 'react';

import { MapContext } from './MapContext';
import useAuth from '../hooks/useAuth';
import mapService from '../services/mapService';
import type { MapPlace } from '../types/map.types';

interface MapProviderProps {
    children: ReactNode;
}

export default function MapProvider({ children }: MapProviderProps) {
    const { usuario, isAuthenticated } = useAuth();

    const [places, setPlaces] = useState<MapPlace[]>([]);
    const [loading, setLoading] = useState(true);
    const [error, setError] = useState<string | null>(null);

    const carregarLocais = useCallback(async () => {
        if (!usuario?.id || !isAuthenticated) {
            setPlaces([]);
            setError(null);
            setLoading(false);
            return;
        }

        try {
            const data = await mapService.listarLocais(usuario.id);

            setPlaces(data);
            setError(null);
        } catch {
            setError('Não foi possível carregar os locais do mapa.');
        } finally {
            setLoading(false);
        }
    }, [usuario, isAuthenticated]);

    const reloadPlaces = useCallback(async () => {
        setLoading(true);
        setError(null);

        await carregarLocais();
    }, [carregarLocais]);

    useEffect(() => {
        let active = true;

        async function inicializar() {
            await Promise.resolve();

            if (active) {
                await carregarLocais();
            }
        }

        void inicializar();

        return () => {
            active = false;
        };
    }, [carregarLocais]);

    return (
        <MapContext.Provider
            value={{
                places,
                loading,
                error,
                reloadPlaces,
            }}
        >
            {children}
        </MapContext.Provider>
    );
}
