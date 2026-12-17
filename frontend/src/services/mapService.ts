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

// Dados temporários para desenvolvimento do mapa.
// As coordenadas e os estabelecimentos são demonstrativos.

const MOCK_PLACES: MapPlace[] = [
    // Unidades de saúde
    {
        id: 'health-1',
        name: 'Unidade de Saúde Demonstrativa',
        category: 'health',
        type: 'ubs',
        latitude: -23.5485,
        longitude: -46.6388,
        address: 'Região central de São Paulo',
        description: 'Exemplo de unidade básica de saúde.',
    },
    {
        id: 'health-2',
        name: 'Hospital Demonstrativo',
        category: 'health',
        type: 'hospital',
        latitude: -23.5565,
        longitude: -46.6295,
        address: 'Região central de São Paulo',
        description: 'Exemplo de estabelecimento hospitalar.',
    },
    {
        id: 'health-3',
        name: 'Posto de Vacinação Demonstrativo',
        category: 'health',
        type: 'vaccination',
        latitude: -23.5425,
        longitude: -46.6475,
        address: 'Região central de São Paulo',
        description: 'Exemplo de posto de vacinação.',
    },

    // Locais de bem-estar
    {
        id: 'wellbeing-1',
        name: 'Parque Demonstrativo',
        category: 'wellbeing',
        type: 'park',
        latitude: -23.5515,
        longitude: -46.6255,
        address: 'Região central de São Paulo',
        description: 'Exemplo de espaço público para lazer e atividade física.',
    },
    {
        id: 'wellbeing-2',
        name: 'Praça Demonstrativa',
        category: 'wellbeing',
        type: 'square',
        latitude: -23.5445,
        longitude: -46.6345,
        address: 'Região central de São Paulo',
        description: 'Exemplo de praça pública.',
    },
    {
        id: 'wellbeing-3',
        name: 'Espaço de Atividade Física',
        category: 'wellbeing',
        type: 'fitness',
        latitude: -23.5595,
        longitude: -46.6415,
        address: 'Região central de São Paulo',
        description: 'Exemplo de espaço para atividades físicas.',
    },

    // Eventos
    {
        id: 'event-1',
        name: 'Campanha de Vacinação',
        category: 'events',
        type: 'vaccination-campaign',
        latitude: -23.5505,
        longitude: -46.6455,
        address: 'Região central de São Paulo',
        description: 'Exemplo de campanha comunitária de vacinação.',
    },
    {
        id: 'event-2',
        name: 'Ação de Saúde Comunitária',
        category: 'events',
        type: 'community-action',
        latitude: -23.5615,
        longitude: -46.6325,
        address: 'Região central de São Paulo',
        description: 'Exemplo de ação de promoção da saúde.',
    },
];

export async function fetchCommunityPlaces(): Promise<MapPlace[]> {
    // Simula a resposta que futuramente virá do backend.
    return MOCK_PLACES;
}
