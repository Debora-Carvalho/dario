import { useEffect, useState } from 'react';
import { MapContainer, TileLayer, CircleMarker, Popup, useMap } from 'react-leaflet';

import { FiHeart, FiMapPin, FiCalendar, FiLayers, FiSearch } from 'react-icons/fi';

import {
    fetchCommunityPlaces,
    type MapPlace,
    type MapPlaceCategory,
} from '../../../../services/mapService';

import './MapPage.css';

import useDocumentTitle from '../../../../hooks/useDocumentTitle';

type CategoryFilter = 'all' | MapPlaceCategory;

const categories = [
    {
        id: 'all' as CategoryFilter,
        title: 'Todos os locais',
        description: 'Visualize todas as opções no mapa',
        icon: <FiLayers />,
        className: 'all',
    },
    {
        id: 'health' as CategoryFilter,
        title: 'Unidades de saúde',
        description: 'UBS, hospitais e postos de vacinação',
        icon: <FiHeart />,
        className: 'health',
    },
    {
        id: 'wellbeing' as CategoryFilter,
        title: 'Locais de bem-estar',
        description: 'Parques, praças e espaços de atividade física',
        icon: <FiMapPin />,
        className: 'wellbeing',
    },
    {
        id: 'events' as CategoryFilter,
        title: 'Eventos',
        description: 'Campanhas e ações comunitárias',
        icon: <FiCalendar />,
        className: 'events',
    },
];

const categoryColors: Record<MapPlaceCategory, string> = {
    health: '#477B58',
    wellbeing: '#B68A42',
    events: '#55799A',
};

const categoryLabels: Record<MapPlaceCategory, string> = {
    health: 'Unidade de saúde',
    wellbeing: 'Bem-estar',
    events: 'Evento',
};

interface MapControllerProps {
    selectedPlace: MapPlace | null;
}

function MapController({ selectedPlace }: MapControllerProps) {
    const map = useMap();

    useEffect(() => {
        if (!selectedPlace) return;

        map.setView([selectedPlace.latitude, selectedPlace.longitude], 16, { animate: true });
    }, [map, selectedPlace]);

    return null;
}

export default function MapPage() {
    const [places, setPlaces] = useState<MapPlace[]>([]);
    const [activeCategory, setActiveCategory] = useState<CategoryFilter>('all');
    const [searchTerm, setSearchTerm] = useState('');
    const [selectedPlace, setSelectedPlace] = useState<MapPlace | null>(null);

    const [isLoading, setIsLoading] = useState(true);
    const [error, setError] = useState<string | null>(null);

    useDocumentTitle('Mapa');

    async function loadPlaces() {
        try {
            setIsLoading(true);
            setError(null);

            const data = await fetchCommunityPlaces();
            setPlaces(data);
        } catch {
            setError('Não foi possível carregar os locais do mapa.');
        } finally {
            setIsLoading(false);
        }
    }

    useEffect(() => {
        let isMounted = true;

        async function initializeMap() {
            try {
                const data = await fetchCommunityPlaces();

                if (isMounted) {
                    setPlaces(data);
                    setError(null);
                }
            } catch {
                if (isMounted) {
                    setError('Não foi possível carregar os locais do mapa.');
                }
            } finally {
                if (isMounted) {
                    setIsLoading(false);
                }
            }
        }

        initializeMap();

        return () => {
            isMounted = false;
        };
    }, []);

    const filteredPlaces = places.filter((place) => {
        const matchesCategory = activeCategory === 'all' || place.category === activeCategory;

        const matchesSearch =
            place.name.toLowerCase().includes(searchTerm.toLowerCase()) ||
            place.address.toLowerCase().includes(searchTerm.toLowerCase());

        return matchesCategory && matchesSearch;
    });

    return (
        <div className="map-page">
            <aside className="map-sidebar">
                <div className="map-sidebar-header">
                    <h1>Mapa</h1>

                    <p>
                        Encontre lugares e iniciativas que ajudam você a cuidar da saúde e do
                        bem-estar.
                    </p>
                </div>

                <div className="map-search">
                    <FiSearch aria-hidden="true" />

                    <input
                        type="search"
                        placeholder="Buscar locais..."
                        aria-label="Buscar locais por nome ou endereço"
                        value={searchTerm}
                        onChange={(event) => setSearchTerm(event.target.value)}
                    />
                </div>

                <section className="map-categories">
                    <h2>O que você procura?</h2>

                    <div className="map-category-list">
                        {categories.map((category) => {
                            const isActive = activeCategory === category.id;

                            const count =
                                category.id === 'all'
                                    ? places.length
                                    : places.filter((place) => place.category === category.id)
                                          .length;

                            return (
                                <button
                                    type="button"
                                    key={category.id}
                                    className={`map-category ${category.className} ${
                                        isActive ? 'active' : ''
                                    }`}
                                    onClick={() => {
                                        setActiveCategory(category.id);
                                        setSelectedPlace(null);
                                    }}
                                    aria-pressed={isActive}
                                >
                                    <div className="map-category-icon">{category.icon}</div>

                                    <div className="map-category-info">
                                        <h3>{category.title}</h3>
                                        <p>{category.description}</p>
                                    </div>

                                    <span className="map-category-count">{count}</span>
                                </button>
                            );
                        })}
                    </div>
                </section>

                <section className="map-place-section">
                    <div className="map-place-heading">
                        <h2>Locais encontrados</h2>
                        <span>{filteredPlaces.length}</span>
                    </div>

                    {isLoading ? (
                        <p className="map-list-message">Carregando locais...</p>
                    ) : error ? (
                        <p className="map-list-message">Não foi possível carregar os locais.</p>
                    ) : filteredPlaces.length === 0 ? (
                        <p className="map-list-message">
                            Nenhum local encontrado. Experimente outra busca ou categoria.
                        </p>
                    ) : (
                        <div className="map-place-list">
                            {filteredPlaces.map((place) => (
                                <button
                                    type="button"
                                    key={place.id}
                                    className={`map-place-item ${
                                        selectedPlace?.id === place.id ? 'selected' : ''
                                    }`}
                                    onClick={() => setSelectedPlace(place)}
                                >
                                    <span className={`map-place-dot ${place.category}`} />

                                    <span className="map-place-details">
                                        <strong>{place.name}</strong>
                                        <small>{categoryLabels[place.category]}</small>
                                        {place.address && <small>{place.address}</small>}
                                    </span>
                                </button>
                            ))}
                        </div>
                    )}
                </section>

                <div className="map-sidebar-footer">
                    <FiMapPin />

                    <p>Encontre recursos de saúde e bem-estar próximos à sua comunidade.</p>
                </div>
            </aside>

            <section className="map-content" aria-label="Mapa da comunidade">
                <div className="map-container">
                    {isLoading && <div className="map-feedback">Carregando locais...</div>}

                    {error && (
                        <div className="map-feedback map-error">
                            <p>{error}</p>

                            <button type="button" onClick={loadPlaces}>
                                Tentar novamente
                            </button>
                        </div>
                    )}

                    {!isLoading && !error && (
                        <MapContainer
                            center={[-23.5505, -46.6333]}
                            zoom={13}
                            scrollWheelZoom
                            className="leaflet-map"
                        >
                            <TileLayer
                                attribution='&copy; <a href="https://www.openstreetmap.org/copyright">OpenStreetMap</a> contributors'
                                url="https://{s}.tile.openstreetmap.fr/hot/{z}/{x}/{y}.png"
                            />

                            <MapController selectedPlace={selectedPlace} />

                            {filteredPlaces.map((place) => (
                                <CircleMarker
                                    key={place.id}
                                    center={[place.latitude, place.longitude]}
                                    radius={selectedPlace?.id === place.id ? 13 : 10}
                                    pathOptions={{
                                        color: '#FFFFFF',
                                        weight: 2,
                                        fillColor: categoryColors[place.category],
                                        fillOpacity: 1,
                                    }}
                                    eventHandlers={{
                                        click: () => setSelectedPlace(place),
                                    }}
                                >
                                    <Popup>
                                        <div className="map-popup">
                                            <span
                                                className={`map-popup-category ${place.category}`}
                                            >
                                                {categoryLabels[place.category]}
                                            </span>

                                            <h3>{place.name}</h3>

                                            {place.description && <p>{place.description}</p>}

                                            {place.address && (
                                                <span className="map-popup-address">
                                                    <FiMapPin />
                                                    {place.address}
                                                </span>
                                            )}
                                        </div>
                                    </Popup>
                                </CircleMarker>
                            ))}
                        </MapContainer>
                    )}
                </div>
            </section>
        </div>
    );
}
