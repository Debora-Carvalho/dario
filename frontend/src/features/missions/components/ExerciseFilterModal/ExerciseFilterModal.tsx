import { useEffect } from 'react';
import { FiX, FiWind, FiTool, FiZap, FiMove, FiCheck } from 'react-icons/fi';

import type { ExerciseCategory } from '../../../../types/exercise.types';

import './ExerciseFilterModal.css';

interface ExerciseFilterModalProps {
    selectedCategory: 'Todos' | ExerciseCategory;
    onSelect: (category: 'Todos' | ExerciseCategory) => void;
    onClose: () => void;
}

const categories = [
    { name: 'Todos', icon: <FiCheck /> },
    { name: 'Alongamento', icon: <FiWind /> },
    { name: 'Fortalecimento', icon: <FiTool /> },
    { name: 'Cardio', icon: <FiZap /> },
    { name: 'Mobilidade', icon: <FiMove /> },
] as const;

export default function ExerciseFilterModal({
    selectedCategory,
    onSelect,
    onClose,
}: ExerciseFilterModalProps) {
    useEffect(() => {
        function handleKeyDown(event: KeyboardEvent) {
            if (event.key === 'Escape') {
                onClose();
            }
        }

        document.addEventListener('keydown', handleKeyDown);

        return () => {
            document.removeEventListener('keydown', handleKeyDown);
        };
    }, [onClose]);

    return (
        <div
            className="exercise-filter-overlay"
            onClick={(event) => {
                if (event.target === event.currentTarget) {
                    onClose();
                }
            }}
        >
            <section
                className="exercise-filter-modal"
                role="dialog"
                aria-modal="true"
                aria-labelledby="exercise-filter-title"
            >
                <header className="exercise-filter-header">
                    <div>
                        <span>PERSONALIZE SUA BUSCA</span>
                        <h2 id="exercise-filter-title">Filtrar exercícios</h2>
                    </div>

                    <button
                        type="button"
                        onClick={onClose}
                        className="exercise-form-filter-close"
                        aria-label="Fechar filtros"
                    >
                        <FiX />
                    </button>
                </header>

                <div className="exercise-filter-options">
                    {categories.map((category) => {
                        const isSelected = selectedCategory === category.name;

                        return (
                            <button
                                key={category.name}
                                type="button"
                                className={isSelected ? 'selected' : ''}
                                onClick={() => onSelect(category.name)}
                                aria-pressed={isSelected}
                            >
                                {category.icon}
                                <span>{category.name}</span>

                                {isSelected && <FiCheck className="exercise-filter-check" />}
                            </button>
                        );
                    })}
                </div>

                <footer className="exercise-filter-footer">
                    <button
                        type="button"
                        className="exercise-filter-clear"
                        onClick={() => onSelect('Todos')}
                    >
                        Limpar filtros
                    </button>

                    <button type="button" className="exercise-filter-apply" onClick={onClose}>
                        Aplicar filtros
                    </button>
                </footer>
            </section>
        </div>
    );
}
