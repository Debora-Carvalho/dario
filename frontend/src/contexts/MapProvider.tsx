import { useCallback, useEffect, useState, type ReactNode } from 'react';

import { MapContext } from './MapContext';
import useAuth from '../hooks/useAuth';
import mapService from '../services/mapService';
import type { MapPlace } from '../types/map.types';

interface MapProviderProps {
    children: ReactNode;
}

function criarLocaisDemonstrativos(
    latitude: number,
    longitude: number,
    localizacao: string
): MapPlace[] {
    const locais: {
        id: string;
        name: string;
        category: MapPlace['category'];
        type: string;
        offsetLat: number;
        offsetLng: number;
        description: string;
    }[] = [
        {
            id: 'mock-health-1',
            name: 'UBS Jardim Esperança',
            category: 'health',
            type: 'Unidade Básica de Saúde',
            offsetLat: 0.008,
            offsetLng: 0.006,
            description: 'Unidade demonstrativa para consultas e atendimento básico.',
        },
        {
            id: 'mock-health-2',
            name: 'Centro de Vacinação Vida',
            category: 'health',
            type: 'Centro de vacinação',
            offsetLat: -0.012,
            offsetLng: 0.009,
            description: 'Local demonstrativo para vacinação e ações preventivas.',
        },
        {
            id: 'mock-health-3',
            name: 'Clínica Bem Cuidar',
            category: 'health',
            type: 'Clínica de saúde',
            offsetLat: 0.004,
            offsetLng: -0.016,
            description: 'Clínica fictícia para consultas e acompanhamento de saúde.',
        },
        {
            id: 'mock-wellbeing-1',
            name: 'Parque das Flores',
            category: 'wellbeing',
            type: 'Parque',
            offsetLat: -0.018,
            offsetLng: -0.012,
            description: 'Espaço demonstrativo para caminhadas e atividades ao ar livre.',
        },
        {
            id: 'mock-wellbeing-2',
            name: 'Praça da Vida',
            category: 'wellbeing',
            type: 'Praça',
            offsetLat: 0.019,
            offsetLng: 0.015,
            description: 'Praça fictícia para lazer e convivência comunitária.',
        },
        {
            id: 'mock-events-1',
            name: 'Espaço Comunidade Saudável',
            category: 'events',
            type: 'Espaço comunitário',
            offsetLat: -0.006,
            offsetLng: 0.023,
            description: 'Local demonstrativo para campanhas e ações comunitárias.',
        },
    ];

    return locais.map((local) => ({
        id: local.id,
        name: local.name,
        category: local.category,
        type: local.type,
        latitude: latitude + local.offsetLat,
        longitude: longitude + local.offsetLng,
        address: localizacao,
        description: local.description,
    }));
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

            if (data.length > 0) {
                setPlaces(data);
                setError(null);
                return;
            }

            const latitude = usuario.latitude ?? -23.5505;
            const longitude = usuario.longitude ?? -46.6333;

            const localizacao =
                usuario.latitude !== null && usuario.longitude !== null
                    ? [usuario.cidade, usuario.estado].filter(Boolean).join(' - ') ||
                      'Região do usuário'
                    : 'Região central de São Paulo - SP';

            setPlaces(criarLocaisDemonstrativos(latitude, longitude, localizacao));
            setError(null);
        } catch {
            const latitude = usuario.latitude ?? -23.5505;
            const longitude = usuario.longitude ?? -46.6333;

            const possuiCoordenadas = usuario.latitude !== null && usuario.longitude !== null;

            const localizacao = possuiCoordenadas
                ? [usuario.cidade, usuario.estado].filter(Boolean).join(' - ') ||
                  'Região do usuário'
                : 'Região central de São Paulo - SP';

            setPlaces(criarLocaisDemonstrativos(latitude, longitude, localizacao));
            setError(null);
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
