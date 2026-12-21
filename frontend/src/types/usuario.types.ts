export type Genero = 'Feminino' | 'Masculino' | 'Não informar';

export type GeneroFormulario = 'FEMALE' | 'MALE' | 'PREFER_NOT_TO_INFORM';

export interface Usuario {
    id: string;
    nome: string;
    email: string;
    dataNascimento: string;
    cep: string | null;
    estado: string | null;
    cidade: string | null;
    latitude: number | null;
    longitude: number | null;
    genero: Genero | null;
    avatarId: string | null;
    isAdmin: boolean;
    criadoEm: string;
}

export interface CriarUsuarioRequest {
    nome: string;
    email: string;
    senha: string;
    dataNascimento: string;
    cep: string | null;
    estado: string | null;
    cidade: string | null;
    latitude: number | null;
    longitude: number | null;
    genero: Genero | null;
    avatarId: string | null;
}

export interface AtualizarPerfilRequest {
    nome: string;
    email: string;
    dataNascimento: string;
    cep: string | null;
    estado: string | null;
    cidade: string | null;
    latitude: number | null;
    longitude: number | null;
    genero: Genero | null;
    avatarId: string | null;
}
