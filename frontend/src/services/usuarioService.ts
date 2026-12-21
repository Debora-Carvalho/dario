import api from '../config/api';

import type { AtualizarPerfilRequest, Usuario } from '../types/usuario.types';

const usuarioService = {
    async buscarMeuPerfil(): Promise<Usuario> {
        const response = await api.get<Usuario>('/api/usuarios/me');

        return response.data;
    },

    async atualizarMeuPerfil(dados: AtualizarPerfilRequest): Promise<Usuario> {
        const response = await api.patch<Usuario>('/api/usuarios/me', dados);

        return response.data;
    },
};

export default usuarioService;
