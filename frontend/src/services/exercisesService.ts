import api from '../config/api';

import type {
    Exercise,
    ExerciseCategory,
    ExerciseDifficulty,
    ExerciseInput,
    ExerciseVisibility,
} from '../types/exercise.types';

interface ApiExercise {
    id: number;
    usuarioId: string | null;
    nome: string;
    descricao: string;
    categoria: string;
    duracaoMinutos: number;
    dificuldade: 'INICIANTE' | 'INTERMEDIARIO' | 'AVANCADO';
    materiais: string | null;
    regiaoCorporal: string;
    videoUrl: string | null;
    visibilidade: 'PUBLICO' | 'PRIVADO';
    ativo: boolean;
    oficial: boolean;
}

interface ApiExercisePayload {
    nome: string;
    descricao: string;
    categoria: string;
    duracaoMinutos: number;
    dificuldade: 'INICIANTE' | 'INTERMEDIARIO' | 'AVANCADO';
    materiais: string | null;
    regiaoCorporal: string;
    videoUrl: string | null;
    visibilidade: 'PUBLICO' | 'PRIVADO';
}

const DIFFICULTY_MAP: Record<ApiExercise['dificuldade'], ExerciseDifficulty> = {
    INICIANTE: 'Iniciante',
    INTERMEDIARIO: 'Intermediário',
    AVANCADO: 'Avançado',
};

const API_DIFFICULTY_MAP: Record<ExerciseDifficulty, ApiExercise['dificuldade']> = {
    Iniciante: 'INICIANTE',
    Intermediário: 'INTERMEDIARIO',
    Avançado: 'AVANCADO',
};

const VISIBILITY_MAP: Record<ApiExercise['visibilidade'], ExerciseVisibility> = {
    PUBLICO: 'PUBLIC',
    PRIVADO: 'PRIVATE',
};

const API_VISIBILITY_MAP: Record<ExerciseVisibility, ApiExercise['visibilidade']> = {
    PUBLIC: 'PUBLICO',
    PRIVATE: 'PRIVADO',
};

function mapExercise(exercise: ApiExercise): Exercise {
    return {
        id: String(exercise.id),
        title: exercise.nome,
        description: exercise.descricao,
        category: exercise.categoria as ExerciseCategory,
        duration: exercise.duracaoMinutos,
        difficulty: DIFFICULTY_MAP[exercise.dificuldade],
        materials: exercise.materiais
            ? exercise.materiais
                  .split(',')
                  .map((item) => item.trim())
                  .filter(Boolean)
            : [],
        bodyRegions: exercise.regiaoCorporal
            .split(',')
            .map((item) => item.trim()) as Exercise['bodyRegions'],
        videoUrl: exercise.videoUrl ?? '',
        visibility: VISIBILITY_MAP[exercise.visibilidade],
        createdBy: exercise.oficial ? null : exercise.usuarioId,
        createdAt: '',
    };
}

function mapPayload(exercise: ExerciseInput): ApiExercisePayload {
    return {
        nome: exercise.title.trim(),
        descricao: exercise.description.trim(),
        categoria: exercise.category,
        duracaoMinutos: exercise.duration,
        dificuldade: API_DIFFICULTY_MAP[exercise.difficulty],
        materiais: exercise.materials.length > 0 ? exercise.materials.join(', ') : null,
        regiaoCorporal: exercise.bodyRegions.join(', '),
        videoUrl: exercise.videoUrl.trim() || null,
        visibilidade: API_VISIBILITY_MAP[exercise.visibility],
    };
}

const exerciseService = {
    async listar(usuarioId: string): Promise<Exercise[]> {
        const response = await api.get<ApiExercise[]>(`/api/usuarios/${usuarioId}/exercicios`);

        return response.data.map(mapExercise);
    },

    async buscarPorId(usuarioId: string, exercicioId: number): Promise<Exercise> {
        const response = await api.get<ApiExercise>(
            `/api/usuarios/${usuarioId}/exercicios/${exercicioId}`
        );

        return mapExercise(response.data);
    },

    async criar(usuarioId: string, dados: ExerciseInput): Promise<Exercise> {
        const response = await api.post<ApiExercise>(
            `/api/usuarios/${usuarioId}/exercicios`,
            mapPayload(dados)
        );

        return mapExercise(response.data);
    },

    async atualizar(
        usuarioId: string,
        exercicioId: number,
        dados: ExerciseInput
    ): Promise<Exercise> {
        const response = await api.put<ApiExercise>(
            `/api/usuarios/${usuarioId}/exercicios/${exercicioId}`,
            mapPayload(dados)
        );

        return mapExercise(response.data);
    },

    async excluir(usuarioId: string, exercicioId: number): Promise<void> {
        await api.delete(`/api/usuarios/${usuarioId}/exercicios/${exercicioId}`);
    },
};

export default exerciseService;
