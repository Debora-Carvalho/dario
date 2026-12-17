import { useEffect, useMemo, useState } from 'react';
import { FiPlus, FiSearch, FiSliders } from 'react-icons/fi';

import ExerciseCard from '../../components/ExerciseCard/ExerciseCard';
import ExerciseFilterModal from '../../components/ExerciseFilterModal/ExerciseFilterModal';
import ExerciseFormModal from '../../components/ExerciseFormModal/ExerciseFormModal';
import ExerciseVideoModal from '../../components/ExerciseVideoModal/ExerciseVideoModal';
import { exercises as initialExercises } from '../../data/exercises';

import type { Exercise, ExerciseCategory } from '../../types/exercise.types';

import useDocumentTitle from '../../../../hooks/useDocumentTitle';

import './HomeExercisesPage.css';

const STORAGE_KEY = 'dario-user-exercises';

function loadExercises(): Exercise[] {
    try {
        const savedExercises = localStorage.getItem(STORAGE_KEY);

        if (savedExercises) {
            const parsedExercises: unknown = JSON.parse(savedExercises);

            if (Array.isArray(parsedExercises)) {
                return [...initialExercises, ...parsedExercises];
            }
        }
    } catch {
        return initialExercises;
    }

    return initialExercises;
}

export default function HomeExercisesPage() {
    useDocumentTitle('Exercícios em casa');

    const [allExercises, setAllExercises] = useState<Exercise[]>(loadExercises);
    const [searchTerm, setSearchTerm] = useState('');
    const [selectedCategory, setSelectedCategory] = useState<'Todos' | ExerciseCategory>('Todos');

    const [selectedExercise, setSelectedExercise] = useState<Exercise | null>(null);
    const [editingExercise, setEditingExercise] = useState<Exercise | null>(null);

    const [isFormOpen, setIsFormOpen] = useState(false);
    const [isFilterOpen, setIsFilterOpen] = useState(false);

    useEffect(() => {
        const userExercises = allExercises.filter((exercise) => exercise.createdBy !== null);

        localStorage.setItem(STORAGE_KEY, JSON.stringify(userExercises));
    }, [allExercises]);

    const filteredExercises = useMemo(() => {
        const normalizedSearch = searchTerm.trim().toLocaleLowerCase('pt-BR');

        return allExercises.filter((exercise) => {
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
    }, [allExercises, searchTerm, selectedCategory]);

    function handleSaveExercise(exercise: Exercise) {
        setAllExercises((previous) => {
            const alreadyExists = previous.some((item) => item.id === exercise.id);

            if (alreadyExists) {
                return previous.map((item) => (item.id === exercise.id ? exercise : item));
            }

            return [...previous, exercise];
        });

        setEditingExercise(null);
    }

    function handleEditExercise(exercise: Exercise) {
        setEditingExercise(exercise);
        setIsFormOpen(true);
    }

    function handleDeleteExercise(exercise: Exercise) {
        const confirmed = window.confirm(`Tem certeza de que deseja excluir "${exercise.title}"?`);

        if (!confirmed) return;

        setAllExercises((previous) => previous.filter((item) => item.id !== exercise.id));
    }

    function handleCloseForm() {
        setIsFormOpen(false);
        setEditingExercise(null);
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

                <button
                    type="button"
                    className="exercise-add-button"
                    onClick={() => setIsFormOpen(true)}
                >
                    <FiPlus aria-hidden="true" />
                    Adicionar exercício
                </button>
            </div>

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

                {filteredExercises.length > 0 ? (
                    <div className="home-exercises-list">
                        {filteredExercises.map((exercise) => (
                            <ExerciseCard
                                key={exercise.id}
                                exercise={exercise}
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

            <ExerciseVideoModal
                exercise={selectedExercise}
                onClose={() => setSelectedExercise(null)}
            />
        </section>
    );
}
