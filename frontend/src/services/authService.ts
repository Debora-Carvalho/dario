import api from '../config/api';

import type { LoginRequest, LoginResponse } from '../types/auth.types';
import type { CriarUsuarioRequest, Usuario } from '../types/usuario.types';

const authService = {
    async login(dados: LoginRequest): Promise<LoginResponse> {
        const response = await api.post<LoginResponse>('/api/auth/login', dados);

        return response.data;
    },

    async cadastrar(dados: CriarUsuarioRequest): Promise<Usuario> {
        const response = await api.post<Usuario>('/api/usuarios', dados);

        return response.data;
    },
};

export default authService;
