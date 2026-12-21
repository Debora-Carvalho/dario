import api from '../config/api';

const exerciseActivityService = {
    async registrar(usuarioId: string, exercicioId: number): Promise<void> {
        await api.post(`/api/usuarios/${usuarioId}/atividades-fisicas`, { exercicioId });
    },
};

export default exerciseActivityService;
