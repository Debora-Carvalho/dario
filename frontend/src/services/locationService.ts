const BRASIL_API_URL = 'https://brasilapi.com.br/api/cep/v2';

const IBGE_URL = 'https://servicodados.ibge.gov.br/api/v1/localidades';

export interface CepResponse {
    cep: string;
    logradouro: string;
    bairro: string;
    localidade: string;
    uf: string;
    ibge?: string;
    latitude?: number;
    longitude?: number;
}

export interface State {
    id: number;
    sigla: string;
    nome: string;
}

export interface Municipality {
    id: number;
    nome: string;
}

export async function getAddressByCep(cep: string): Promise<CepResponse> {
    const cleanCep = cep.replace(/\D/g, '');

    if (cleanCep.length !== 8) {
        throw new Error('O CEP deve conter 8 números.');
    }

    const response = await fetch(`${BRASIL_API_URL}/${cleanCep}`);

    if (response.status === 404) {
        throw new Error('CEP não encontrado.');
    }

    if (!response.ok) {
        throw new Error('Não foi possível consultar o CEP.');
    }

    const data = await response.json();

    const coordinates = data.location?.coordinates;

    return {
        cep: data.cep,
        logradouro: data.street ?? '',
        bairro: data.neighborhood ?? '',
        localidade: data.city,
        uf: data.state,
        latitude:
            coordinates?.latitude != null && Number.isFinite(Number(coordinates.latitude))
                ? Number(coordinates.latitude)
                : undefined,
        longitude:
            coordinates?.longitude != null && Number.isFinite(Number(coordinates.longitude))
                ? Number(coordinates.longitude)
                : undefined,
    };
}

export async function getStates(): Promise<State[]> {
    const response = await fetch(`${IBGE_URL}/estados?orderBy=nome`);

    if (!response.ok) {
        throw new Error('Não foi possível carregar os estados.');
    }

    return response.json();
}

export async function getMunicipalities(uf: string): Promise<Municipality[]> {
    const response = await fetch(`${IBGE_URL}/estados/${uf}/municipios?orderBy=nome`);

    if (!response.ok) {
        throw new Error('Não foi possível carregar os municípios.');
    }

    return response.json();
}
