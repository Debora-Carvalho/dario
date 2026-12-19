export interface LoginRequest {
    email: string;
    senha: string;
}

export interface LoginResponse {
    tokenType: string;
    accessToken: string;
    expiresIn: number;
    usuarioId: string;
    nome: string;
    email: string;
    admin: boolean;
}
