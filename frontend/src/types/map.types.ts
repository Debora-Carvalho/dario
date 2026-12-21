export type MapPlaceCategory = 'health' | 'wellbeing' | 'events';

export interface MapPlace {
    id: string;
    name: string;
    category: MapPlaceCategory;
    type: string;
    latitude: number;
    longitude: number;
    address: string;
    description?: string;
}

export interface MapPlaceApiResponse {
    id: string;
    nome: string;
    categoria: MapPlaceCategory;
    tipo: string;
    latitude: number;
    longitude: number;
    endereco: string;
    descricao?: string;
}

export interface MapContextData {
    places: MapPlace[];
    loading: boolean;
    error: string | null;
    reloadPlaces: () => Promise<void>;
}
