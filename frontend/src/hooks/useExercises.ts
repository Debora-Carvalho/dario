import { useCallback, useEffect, useState } from 'react';

import exerciseService from '../services/exercisesService';

import type { Exercise, ExerciseInput } from '../types/exercise.types';

export default function useExercises(usuarioId: string | undefined) {
    const [exercises, setExercises] = useState<Exercise[]>([]);
    const [loading, setLoading] = useState(true);
    const [error, setError] = useState<string | null>(null);

    const carregarExercicios = useCallback(async () => {
        if (!usuarioId) {
            return;
        }

        setError(null);

        try {
            const resultado = await exerciseService.listar(usuarioId);
            setExercises(resultado);
        } catch {
            setError('Não foi possível carregar os exercícios.');
        }
    }, [usuarioId]);

    useEffect(() => {
        let ativo = true;

        async function carregar() {
            if (!usuarioId) {
                return;
            }

            try {
                const resultado = await exerciseService.listar(usuarioId);

                if (ativo) {
                    setExercises(resultado);
                    setError(null);
                }
            } catch {
                if (ativo) {
                    setError('Não foi possível carregar os exercícios.');
                }
            } finally {
                if (ativo) {
                    setLoading(false);
                }
            }
        }

        void carregar();

        return () => {
            ativo = false;
        };
    }, [usuarioId]);

    const criarExercicio = useCallback(
        async (dados: ExerciseInput) => {
            if (!usuarioId) {
                throw new Error('Usuário não autenticado.');
            }

            const novoExercicio = await exerciseService.criar(usuarioId, dados);

            setExercises((previous) => [...previous, novoExercicio]);

            return novoExercicio;
        },
        [usuarioId]
    );

    const atualizarExercicio = useCallback(
        async (exercicioId: string, dados: ExerciseInput) => {
            if (!usuarioId) {
                throw new Error('Usuário não autenticado.');
            }

            const exercicioAtualizado = await exerciseService.atualizar(
                usuarioId,
                Number(exercicioId),
                dados
            );

            setExercises((previous) =>
                previous.map((item) =>
                    item.id === exercicioAtualizado.id ? exercicioAtualizado : item
                )
            );

            return exercicioAtualizado;
        },
        [usuarioId]
    );

    const excluirExercicio = useCallback(
        async (exercicioId: string) => {
            if (!usuarioId) {
                throw new Error('Usuário não autenticado.');
            }

            await exerciseService.excluir(usuarioId, Number(exercicioId));

            setExercises((previous) => previous.filter((item) => item.id !== exercicioId));
        },
        [usuarioId]
    );

    return {
        exercises,
        loading,
        error,
        carregarExercicios,
        criarExercicio,
        atualizarExercicio,
        excluirExercicio,
    };
}
