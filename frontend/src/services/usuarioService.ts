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

    async excluirMinhaConta(usuarioId: string): Promise<void> {
        await api.delete(`/api/usuarios/${usuarioId}`);
    },
};

export default usuarioService;
