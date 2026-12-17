import { useState } from 'react';

import ExerciseCard from '../../components/ExerciseCard/ExerciseCard';
import ExerciseVideoModal from '../../components/ExerciseVideoModal/ExerciseVideoModal';
import { exercises } from '../../data/exercises';

import type { Exercise, ExerciseCategory } from '../../types/exercise.types';

import useDocumentTitle from '../../../../hooks/useDocumentTitle';

import './HomeExercisesPage.css';

const categories: Array<'Todos' | ExerciseCategory> = [
    'Todos',
    'Alongamento',
    'Fortalecimento',
    'Cardio',
    'Mobilidade',
];

export default function HomeExercisesPage() {
    useDocumentTitle('Exercícios em casa');

    const [selectedCategory, setSelectedCategory] = useState<'Todos' | ExerciseCategory>('Todos');

    const [selectedExercise, setSelectedExercise] = useState<Exercise | null>(null);

    const filteredExercises =
        selectedCategory === 'Todos'
            ? exercises
            : exercises.filter((exercise) => exercise.category === selectedCategory);

    return (
        <section className="home-exercises-page">
            <header className="home-exercises-header">
                <div>
                    <h1>Exercícios em casa</h1>
                    <p>Faça atividades físicas sem precisar sair de casa.</p>
                </div>
            </header>

            <nav
                className="exercise-category-filters"
                aria-label="Filtrar exercícios por categoria"
            >
                {categories.map((category) => (
                    <button
                        key={category}
                        type="button"
                        className={selectedCategory === category ? 'active' : ''}
                        onClick={() => setSelectedCategory(category)}
                        aria-pressed={selectedCategory === category}
                    >
                        {category}
                    </button>
                ))}
            </nav>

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
                            />
                        ))}
                    </div>
                ) : (
                    <div className="home-exercises-empty">
                        <p>Nenhum exercício encontrado nesta categoria.</p>
                    </div>
                )}
            </div>

            <ExerciseVideoModal
                exercise={selectedExercise}
                onClose={() => setSelectedExercise(null)}
            />
        </section>
    );
}
