import { useEffect, useState, type FormEvent } from 'react';
import { FiX } from 'react-icons/fi';

import type {
    Exercise,
    ExerciseCategory,
    ExerciseDifficulty,
    ExerciseVisibility,
    BodyRegion,
} from '../../types/exercise.types';

import './ExerciseFormModal.css';

interface ExerciseFormModalProps {
    exercise: Exercise | null;
    onClose: () => void;
    onSave: (exercise: Exercise) => void;
}

const categories: ExerciseCategory[] = ['Alongamento', 'Fortalecimento', 'Cardio', 'Mobilidade'];

const difficulties: ExerciseDifficulty[] = ['Iniciante', 'Intermediário', 'Avançado'];

const bodyRegions: BodyRegion[] = [
    'Pernas',
    'Glúteos',
    'Abdômen',
    'Braços',
    'Peito',
    'Costas',
    'Ombros',
    'Corpo inteiro',
];

export default function ExerciseFormModal({ exercise, onClose, onSave }: ExerciseFormModalProps) {
    const [title, setTitle] = useState('');
    const [description, setDescription] = useState('');
    const [category, setCategory] = useState<ExerciseCategory>('Alongamento');
    const [duration, setDuration] = useState('10');
    const [difficulty, setDifficulty] = useState<ExerciseDifficulty>('Iniciante');
    const [materials, setMaterials] = useState('');
    const [selectedRegions, setSelectedRegions] = useState<BodyRegion[]>([]);
    const [videoUrl, setVideoUrl] = useState('');
    const [visibility, setVisibility] = useState<ExerciseVisibility>('PUBLIC');

    useEffect(() => {
        if (exercise) {
            setTitle(exercise.title);
            setDescription(exercise.description);
            setCategory(exercise.category);
            setDuration(String(exercise.duration));
            setDifficulty(exercise.difficulty);
            setMaterials(exercise.materials.join(', '));
            setSelectedRegions(exercise.bodyRegions);
            setVideoUrl(exercise.videoUrl);
            setVisibility(exercise.visibility);
        } else {
            setTitle('');
            setDescription('');
            setCategory('Alongamento');
            setDuration('10');
            setDifficulty('Iniciante');
            setMaterials('');
            setSelectedRegions([]);
            setVideoUrl('');
            setVisibility('PUBLIC');
        }
    }, [exercise]);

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

    function toggleRegion(region: BodyRegion) {
        setSelectedRegions((previous) =>
            previous.includes(region)
                ? previous.filter((item) => item !== region)
                : [...previous, region]
        );
    }

    function handleSubmit(event: FormEvent<HTMLFormElement>) {
        event.preventDefault();

        const newExercise: Exercise = {
            id: exercise?.id ?? crypto.randomUUID(),
            title: title.trim(),
            description: description.trim(),
            category,
            duration: Number(duration),
            difficulty,
            materials: materials
                .split(',')
                .map((item) => item.trim())
                .filter(Boolean),
            bodyRegions: selectedRegions,
            videoUrl: videoUrl.trim(),
            visibility,
            createdBy: exercise?.createdBy ?? 'current-user',
            createdAt: exercise?.createdAt ?? new Date().toISOString().slice(0, 10),
        };

        onSave(newExercise);
        onClose();
    }

    return (
        <div
            className="exercise-form-overlay"
            onClick={(event) => {
                if (event.target === event.currentTarget) {
                    onClose();
                }
            }}
        >
            <section
                className="exercise-form-modal"
                role="dialog"
                aria-modal="true"
                aria-labelledby="exercise-form-title"
            >
                <header className="exercise-form-header">
                    <div>
                        <span>{exercise ? 'SEU EXERCÍCIO' : 'NOVO EXERCÍCIO'}</span>
                        <h2 id="exercise-form-title">
                            {exercise ? 'Editar exercício' : 'Adicionar exercício'}
                        </h2>
                    </div>

                    <button
                        type="button"
                        className="exercise-form-close"
                        onClick={onClose}
                        aria-label="Fechar formulário"
                    >
                        <FiX aria-hidden="true" />
                    </button>
                </header>

                <form onSubmit={handleSubmit} className="exercise-form">
                    <label>
                        Nome do exercício
                        <input
                            type="text"
                            value={title}
                            onChange={(event) => setTitle(event.target.value)}
                            placeholder="Ex.: Alongamento de pernas"
                            maxLength={100}
                            required
                        />
                    </label>

                    <label>
                        Descrição
                        <textarea
                            value={description}
                            onChange={(event) => setDescription(event.target.value)}
                            placeholder="Descreva como realizar o exercício."
                            rows={3}
                            maxLength={500}
                            required
                        />
                    </label>

                    <div className="exercise-form-grid">
                        <label>
                            Categoria
                            <select
                                value={category}
                                onChange={(event) =>
                                    setCategory(event.target.value as ExerciseCategory)
                                }
                            >
                                {categories.map((item) => (
                                    <option key={item} value={item}>
                                        {item}
                                    </option>
                                ))}
                            </select>
                        </label>

                        <label>
                            Duração média (minutos)
                            <input
                                type="number"
                                min="1"
                                max="240"
                                value={duration}
                                onChange={(event) => setDuration(event.target.value)}
                                required
                            />
                        </label>

                        <label>
                            Dificuldade
                            <select
                                value={difficulty}
                                onChange={(event) =>
                                    setDifficulty(event.target.value as ExerciseDifficulty)
                                }
                            >
                                {difficulties.map((item) => (
                                    <option key={item} value={item}>
                                        {item}
                                    </option>
                                ))}
                            </select>
                        </label>
                    </div>

                    <label>
                        Materiais necessários
                        <input
                            type="text"
                            value={materials}
                            onChange={(event) => setMaterials(event.target.value)}
                            placeholder="Ex.: Colchonete, cadeira"
                        />
                        <span className="exercise-form-hint">
                            Separe os materiais por vírgula. Deixe vazio se não precisar de nenhum.
                        </span>
                    </label>

                    <fieldset className="exercise-form-regions">
                        <legend>Partes do corpo trabalhadas</legend>

                        <div>
                            {bodyRegions.map((region) => (
                                <label key={region}>
                                    <input
                                        type="checkbox"
                                        checked={selectedRegions.includes(region)}
                                        onChange={() => toggleRegion(region)}
                                    />
                                    {region}
                                </label>
                            ))}
                        </div>

                        {selectedRegions.length === 0 && (
                            <span className="exercise-form-hint">
                                Selecione pelo menos uma região.
                            </span>
                        )}
                    </fieldset>

                    <label>
                        Link de demonstração no YouTube
                        <input
                            type="url"
                            value={videoUrl}
                            onChange={(event) => setVideoUrl(event.target.value)}
                            placeholder="https://www.youtube.com/watch?v=..."
                        />
                        <span className="exercise-form-hint">
                            Campo opcional. Utilize um link de vídeo do YouTube.
                        </span>
                    </label>

                    <fieldset className="exercise-form-visibility">
                        <legend>Visibilidade do exercício</legend>

                        <label>
                            <input
                                type="radio"
                                name="exercise-visibility"
                                value="PUBLIC"
                                checked={visibility === 'PUBLIC'}
                                onChange={() => setVisibility('PUBLIC')}
                            />
                            Público
                            <span>Outros usuários poderão encontrar este exercício.</span>
                        </label>

                        <label>
                            <input
                                type="radio"
                                name="exercise-visibility"
                                value="PRIVATE"
                                checked={visibility === 'PRIVATE'}
                                onChange={() => setVisibility('PRIVATE')}
                            />
                            Privado
                            <span>Somente você poderá visualizar este exercício.</span>
                        </label>
                    </fieldset>

                    <div className="exercise-form-actions">
                        <button type="button" className="exercise-form-cancel" onClick={onClose}>
                            Cancelar
                        </button>

                        <button
                            type="submit"
                            className="exercise-form-submit"
                            disabled={selectedRegions.length === 0}
                        >
                            {exercise ? 'Salvar alterações' : 'Adicionar exercício'}
                        </button>
                    </div>
                </form>
            </section>
        </div>
    );
}
