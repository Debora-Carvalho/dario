import { useEffect, useState, type FormEvent } from 'react';
import { FiX, FiGlobe, FiLock } from 'react-icons/fi';
import Button from '../../../../components/ui/Button/Button';
import Input from '../../../../components/ui/Input/Input';
import type {
    Exercise,
    ExerciseCategory,
    ExerciseDifficulty,
    ExerciseVisibility,
    BodyRegion,
} from '../../../../types/exercise.types';
import './ExerciseFormModal.css';

interface ExerciseFormModalProps {
    exercise: Exercise | null;
    onClose: () => void;
    onSave: (exercise: Exercise) => Promise<void>;
}

interface ExerciseFormData {
    title: string;
    description: string;
    category: ExerciseCategory;
    duration: string;
    difficulty: ExerciseDifficulty;
    materials: string;
    selectedRegions: BodyRegion[];
    videoUrl: string;
    visibility: ExerciseVisibility;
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

function getInitialFormData(exercise: Exercise | null): ExerciseFormData {
    return {
        title: exercise?.title ?? '',
        description: exercise?.description ?? '',
        category: exercise?.category ?? 'Alongamento',
        duration: String(exercise?.duration ?? 10),
        difficulty: exercise?.difficulty ?? 'Iniciante',
        materials: exercise?.materials.join(', ') ?? '',
        selectedRegions: exercise?.bodyRegions ?? [],
        videoUrl: exercise?.videoUrl ?? '',
        visibility: exercise?.visibility ?? 'PUBLIC',
    };
}

export default function ExerciseFormModal(props: ExerciseFormModalProps) {
    return <ExerciseFormModalContent key={props.exercise?.id ?? 'new-exercise'} {...props} />;
}

function ExerciseFormModalContent({ exercise, onClose, onSave }: ExerciseFormModalProps) {
    const [formData, setFormData] = useState<ExerciseFormData>(() => getInitialFormData(exercise));
    const [isSaving, setIsSaving] = useState(false);
    const [error, setError] = useState<string | null>(null);

    function handleClose() {
        if (!isSaving) {
            onClose();
        }
    }

    useEffect(() => {
        function handleKeyDown(event: KeyboardEvent) {
            if (event.key === 'Escape') {
                handleClose();
            }
        }

        document.addEventListener('keydown', handleKeyDown);

        return () => {
            document.removeEventListener('keydown', handleKeyDown);
        };
    }, [isSaving, onClose]);

    function updateField<K extends keyof ExerciseFormData>(field: K, value: ExerciseFormData[K]) {
        setFormData((previous) => ({
            ...previous,
            [field]: value,
        }));
        setError(null);
    }

    function toggleRegion(region: BodyRegion) {
        setFormData((previous) => ({
            ...previous,
            selectedRegions: previous.selectedRegions.includes(region)
                ? previous.selectedRegions.filter((item) => item !== region)
                : [...previous.selectedRegions, region],
        }));
        setError(null);
    }

    async function handleSubmit(event: FormEvent<HTMLFormElement>) {
        event.preventDefault();

        if (isSaving || formData.selectedRegions.length === 0) {
            return;
        }

        const newExercise: Exercise = {
            id: exercise?.id ?? crypto.randomUUID(),
            title: formData.title.trim(),
            description: formData.description.trim(),
            category: formData.category,
            duration: Number(formData.duration),
            difficulty: formData.difficulty,
            materials: formData.materials
                .split(',')
                .map((item) => item.trim())
                .filter(Boolean),
            bodyRegions: formData.selectedRegions,
            videoUrl: formData.videoUrl.trim(),
            visibility: formData.visibility,
            createdBy: exercise?.createdBy ?? 'current-user',
            createdAt: exercise?.createdAt ?? new Date().toISOString().slice(0, 10),
        };

        setIsSaving(true);
        setError(null);

        try {
            await onSave(newExercise);
            onClose();
        } catch {
            setError(
                'Não foi possível salvar o exercício. Verifique sua conexão e tente novamente.'
            );
        } finally {
            setIsSaving(false);
        }
    }

    return (
        <div
            className="exercise-form-overlay"
            onClick={(event) => {
                if (event.target === event.currentTarget) {
                    handleClose();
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

                    <Button
                        variant="ghost"
                        className="exercise-form-close"
                        onClick={handleClose}
                        disabled={isSaving}
                        icon={<FiX aria-hidden="true" />}
                        aria-label="Fechar formulário"
                    >
                        Fechar
                    </Button>
                </header>

                <form onSubmit={handleSubmit} className="exercise-form">
                    <Input
                        label="Nome do exercício"
                        type="text"
                        value={formData.title}
                        onChange={(event) => updateField('title', event.target.value)}
                        placeholder="Ex.: Alongamento de pernas"
                        maxLength={120}
                        required
                    />

                    <label className="exercise-form-textarea">
                        Descrição
                        <textarea
                            value={formData.description}
                            onChange={(event) => updateField('description', event.target.value)}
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
                                value={formData.category}
                                onChange={(event) =>
                                    updateField('category', event.target.value as ExerciseCategory)
                                }
                            >
                                {categories.map((item) => (
                                    <option key={item} value={item}>
                                        {item}
                                    </option>
                                ))}
                            </select>
                        </label>

                        <Input
                            label="Duração média (minutos)"
                            type="number"
                            min="1"
                            max="240"
                            value={formData.duration}
                            onChange={(event) => updateField('duration', event.target.value)}
                            required
                        />

                        <label>
                            Dificuldade
                            <select
                                value={formData.difficulty}
                                onChange={(event) =>
                                    updateField(
                                        'difficulty',
                                        event.target.value as ExerciseDifficulty
                                    )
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

                    <Input
                        label="Materiais necessários"
                        type="text"
                        value={formData.materials}
                        onChange={(event) => updateField('materials', event.target.value)}
                        placeholder="Ex.: Colchonete, cadeira"
                    />

                    <span className="exercise-form-hint">
                        Separe os materiais por vírgula. Deixe vazio se não precisar de nenhum.
                    </span>

                    <fieldset className="exercise-form-regions">
                        <legend>Partes do corpo trabalhadas</legend>

                        <div>
                            {bodyRegions.map((region) => (
                                <label key={region}>
                                    <input
                                        type="checkbox"
                                        checked={formData.selectedRegions.includes(region)}
                                        onChange={() => toggleRegion(region)}
                                        disabled={isSaving}
                                    />
                                    {region}
                                </label>
                            ))}
                        </div>

                        {formData.selectedRegions.length === 0 && (
                            <span className="exercise-form-hint">
                                Selecione pelo menos uma região.
                            </span>
                        )}
                    </fieldset>

                    <Input
                        label="Link de demonstração no YouTube"
                        type="url"
                        value={formData.videoUrl}
                        onChange={(event) => updateField('videoUrl', event.target.value)}
                        placeholder="https://www.youtube.com/watch?v=..."
                    />

                    <span className="exercise-form-hint">
                        Campo opcional. Utilize um link de vídeo do YouTube.
                    </span>

                    <fieldset className="exercise-form-visibility">
                        <legend>Visibilidade do exercício</legend>

                        <div className="exercise-form-visibility-options">
                            <label
                                className={
                                    formData.visibility === 'PUBLIC'
                                        ? 'exercise-visibility-option selected'
                                        : 'exercise-visibility-option'
                                }
                            >
                                <input
                                    type="radio"
                                    name="exercise-visibility"
                                    value="PUBLIC"
                                    checked={formData.visibility === 'PUBLIC'}
                                    onChange={() => updateField('visibility', 'PUBLIC')}
                                    disabled={isSaving}
                                />

                                <FiGlobe aria-hidden="true" />

                                <strong>Público</strong>

                                <span>Outros usuários poderão encontrar este exercício.</span>
                            </label>

                            <label
                                className={
                                    formData.visibility === 'PRIVATE'
                                        ? 'exercise-visibility-option selected'
                                        : 'exercise-visibility-option'
                                }
                            >
                                <input
                                    type="radio"
                                    name="exercise-visibility"
                                    value="PRIVATE"
                                    checked={formData.visibility === 'PRIVATE'}
                                    onChange={() => updateField('visibility', 'PRIVATE')}
                                    disabled={isSaving}
                                />

                                <FiLock aria-hidden="true" />

                                <strong>Privado</strong>

                                <span>Somente você poderá visualizar este exercício.</span>
                            </label>
                        </div>
                    </fieldset>

                    {error && (
                        <div className="exercise-form-error" role="alert">
                            {error}
                        </div>
                    )}

                    <div className="exercise-form-actions">
                        <Button
                            type="button"
                            variant="outline"
                            className="exercise-form-cancel"
                            onClick={handleClose}
                            disabled={isSaving}
                        >
                            Cancelar
                        </Button>

                        <Button
                            type="submit"
                            variant="primary"
                            className="exercise-form-submit"
                            disabled={isSaving || formData.selectedRegions.length === 0}
                        >
                            {isSaving
                                ? 'Salvando...'
                                : exercise
                                  ? 'Salvar alterações'
                                  : 'Adicionar exercício'}
                        </Button>
                    </div>
                </form>
            </section>
        </div>
    );
}
