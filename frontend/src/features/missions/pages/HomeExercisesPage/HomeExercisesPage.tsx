import { useMemo, useState } from 'react';
import { FiPlus, FiSearch, FiSliders } from 'react-icons/fi';

import ExerciseCard from '../../components/ExerciseCard/ExerciseCard';
import ExerciseFilterModal from '../../components/ExerciseFilterModal/ExerciseFilterModal';
import ExerciseFormModal from '../../components/ExerciseFormModal/ExerciseFormModal';
import ExerciseVideoModal from '../../components/ExerciseVideoModal/ExerciseVideoModal';
import ExerciseSessionModal from '../../components/ExerciseSessionModal/ExerciseSessionModal';
import exerciseActivityService from '../../../../services/exerciseActivityService';

import type { Exercise, ExerciseCategory, ExerciseInput } from '../../../../types/exercise.types';

import useAuth from '../../../../hooks/useAuth';
import useExercises from '../../../../hooks/useExercises';
import useDocumentTitle from '../../../../hooks/useDocumentTitle';

import './HomeExercisesPage.css';

export default function HomeExercisesPage() {
    useDocumentTitle('Exercícios em casa');

    const { usuario } = useAuth();

    const [startingExercise, setStartingExercise] = useState<Exercise | null>(null);

    const { exercises, loading, error, criarExercicio, atualizarExercicio, excluirExercicio } =
        useExercises(usuario?.id);

    const [searchTerm, setSearchTerm] = useState('');
    const [selectedCategory, setSelectedCategory] = useState<'Todos' | ExerciseCategory>('Todos');

    const [selectedExercise, setSelectedExercise] = useState<Exercise | null>(null);
    const [editingExercise, setEditingExercise] = useState<Exercise | null>(null);

    const [isFormOpen, setIsFormOpen] = useState(false);
    const [isFilterOpen, setIsFilterOpen] = useState(false);
    const [operationError, setOperationError] = useState<string | null>(null);

    const filteredExercises = useMemo(() => {
        const normalizedSearch = searchTerm.trim().toLocaleLowerCase('pt-BR');

        return exercises.filter((exercise) => {
            const matchesCategory =
                selectedCategory === 'Todos' || exercise.category === selectedCategory;

            const searchableContent = [
                exercise.title,
                exercise.description,
                exercise.category,
                ...exercise.bodyRegions,
            ]
                .join(' ')
                .toLocaleLowerCase('pt-BR');

            return matchesCategory && searchableContent.includes(normalizedSearch);
        });
    }, [exercises, searchTerm, selectedCategory]);

    async function handleSaveExercise(exercise: Exercise) {
        const dados: ExerciseInput = {
            title: exercise.title,
            description: exercise.description,
            category: exercise.category,
            duration: exercise.duration,
            difficulty: exercise.difficulty,
            materials: exercise.materials,
            bodyRegions: exercise.bodyRegions,
            videoUrl: exercise.videoUrl,
            visibility: exercise.visibility,
        };

        if (editingExercise) {
            await atualizarExercicio(editingExercise.id, dados);
        } else {
            await criarExercicio(dados);
        }

        setOperationError(null);
        handleCloseForm();
    }

    async function handleCompleteExercise(exercise: Exercise) {
        if (!usuario) {
            throw new Error('Usuário não autenticado.');
        }

        await exerciseActivityService.registrar(usuario.id, Number(exercise.id));
    }

    function handleEditExercise(exercise: Exercise) {
        setOperationError(null);
        setEditingExercise(exercise);
        setIsFormOpen(true);
    }

    async function handleDeleteExercise(exercise: Exercise) {
        const confirmed = window.confirm(`Tem certeza de que deseja excluir "${exercise.title}"?`);

        if (!confirmed) return;

        setOperationError(null);

        try {
            await excluirExercicio(exercise.id);
        } catch {
            setOperationError('Não foi possível excluir o exercício. Tente novamente.');
        }
    }

    function handleCloseForm() {
        setIsFormOpen(false);
        setEditingExercise(null);
    }

    function handleOpenForm() {
        setOperationError(null);
        setEditingExercise(null);
        setIsFormOpen(true);
    }

    return (
        <section className="home-exercises-page">
            <header className="home-exercises-header">
                <div>
                    <h1>Exercícios em casa</h1>
                    <p>Faça atividades físicas sem precisar sair de casa.</p>
                </div>
            </header>

            <div className="home-exercises-toolbar">
                <div className="home-exercises-search-group">
                    <div className="exercise-search">
                        <FiSearch aria-hidden="true" />

                        <input
                            type="search"
                            value={searchTerm}
                            onChange={(event) => setSearchTerm(event.target.value)}
                            placeholder="Pesquisar exercícios..."
                            aria-label="Pesquisar exercícios"
                        />
                    </div>

                    <button
                        type="button"
                        className={`exercise-filter-button ${
                            selectedCategory !== 'Todos' ? 'active' : ''
                        }`}
                        onClick={() => setIsFilterOpen(true)}
                        aria-label="Filtrar exercícios"
                        aria-pressed={selectedCategory !== 'Todos'}
                    >
                        <FiSliders aria-hidden="true" />
                        Filtros
                        {selectedCategory !== 'Todos' && (
                            <span className="exercise-filter-indicator" />
                        )}
                    </button>
                </div>

                <button type="button" className="exercise-add-button" onClick={handleOpenForm}>
                    <FiPlus aria-hidden="true" />
                    Adicionar exercício
                </button>
            </div>

            {operationError && (
                <div className="home-exercises-error" role="alert">
                    {operationError}
                </div>
            )}

            {error && (
                <div className="home-exercises-error" role="alert">
                    {error}
                </div>
            )}

            <div className="home-exercises-results">
                <div className="home-exercises-results-header">
                    <h2>
                        {selectedCategory === 'Todos' ? 'Todos os exercícios' : selectedCategory}
                    </h2>

                    <span>
                        {filteredExercises.length}{' '}
                        {filteredExercises.length === 1 ? 'exercício' : 'exercícios'}
                    </span>
                </div>

                {loading ? (
                    <div className="home-exercises-empty">
                        <p>Carregando exercícios...</p>
                    </div>
                ) : filteredExercises.length > 0 ? (
                    <div className="home-exercises-list">
                        {filteredExercises.map((exercise) => (
                            <ExerciseCard
                                key={exercise.id}
                                exercise={exercise}
                                onStart={setStartingExercise}
                                onWatchVideo={setSelectedExercise}
                                onEdit={
                                    exercise.createdBy !== null ? handleEditExercise : undefined
                                }
                                onDelete={
                                    exercise.createdBy !== null ? handleDeleteExercise : undefined
                                }
                            />
                        ))}
                    </div>
                ) : (
                    <div className="home-exercises-empty">
                        <p>
                            {searchTerm.trim()
                                ? 'Nenhum exercício encontrado para sua pesquisa.'
                                : 'Nenhum exercício encontrado nesta categoria.'}
                        </p>
                    </div>
                )}
            </div>

            {isFilterOpen && (
                <ExerciseFilterModal
                    selectedCategory={selectedCategory}
                    onSelect={setSelectedCategory}
                    onClose={() => setIsFilterOpen(false)}
                />
            )}

            {isFormOpen && (
                <ExerciseFormModal
                    exercise={editingExercise}
                    onClose={handleCloseForm}
                    onSave={handleSaveExercise}
                />
            )}

            {startingExercise && (
                <ExerciseSessionModal
                    exercise={startingExercise}
                    onClose={() => setStartingExercise(null)}
                    onComplete={handleCompleteExercise}
                />
            )}

            <ExerciseVideoModal
                exercise={selectedExercise}
                onClose={() => setSelectedExercise(null)}
            />
        </section>
    );
}
