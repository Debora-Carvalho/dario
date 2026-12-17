const VIACEP_URL = 'https://viacep.com.br/ws';
const IBGE_URL = 'https://servicodados.ibge.gov.br/api/v1/localidades';

export interface ViaCepResponse {
    cep: string;
    logradouro: string;
    bairro: string;
    localidade: string;
    uf: string;
    ibge: string;
    erro?: boolean;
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

export async function getAddressByCep(cep: string): Promise<ViaCepResponse> {
    const cleanCep = cep.replace(/\D/g, '');

    if (cleanCep.length !== 8) {
        throw new Error('O CEP deve conter 8 números.');
    }

    const response = await fetch(`${VIACEP_URL}/${cleanCep}/json/`);

    if (!response.ok) {
        throw new Error('Não foi possível consultar o CEP.');
    }

    const data: ViaCepResponse = await response.json();

    if (data.erro) {
        throw new Error('CEP não encontrado.');
    }

    return data;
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
