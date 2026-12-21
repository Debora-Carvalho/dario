import { useEffect, type FormEvent } from 'react';
import { FiGlobe, FiLock, FiX } from 'react-icons/fi';

import Button from '../../../../components/ui/Button/Button';
import Input from '../../../../components/ui/Input/Input';

import { categories } from '../../data/eventsData';

import type { EventFormData } from '../../../../types/events.types';

import './EventFormModal.css';

interface EventFormModalProps {
    isOpen: boolean;
    editingEventId: number | null;
    formData: EventFormData;
    onChange: (data: EventFormData) => void;
    onClose: () => void;
    onSubmit: (event: FormEvent<HTMLFormElement>) => void;
    submitting: boolean;
}

export default function EventFormModal({
    isOpen,
    editingEventId,
    formData,
    onChange,
    onClose,
    onSubmit,
    submitting,
}: EventFormModalProps) {
    useEffect(() => {
        if (!isOpen) {
            return;
        }

        function handleKeyDown(event: KeyboardEvent) {
            if (event.key === 'Escape') {
                onClose();
            }
        }

        document.addEventListener('keydown', handleKeyDown);

        return () => {
            document.removeEventListener('keydown', handleKeyDown);
        };
    }, [isOpen, onClose]);

    if (!isOpen) {
        return null;
    }

    function updateField<K extends keyof EventFormData>(field: K, value: EventFormData[K]) {
        onChange({
            ...formData,
            [field]: value,
        });
    }

    return (
        <div
            className="event-form-overlay"
            onMouseDown={(event) => {
                if (event.target === event.currentTarget) {
                    onClose();
                }
            }}
        >
            <section
                className="event-form-modal"
                role="dialog"
                aria-modal="true"
                aria-labelledby="event-form-title"
            >
                <header className="event-form-header">
                    <div>
                        <span>SUA AGENDA</span>
                        <h2 id="event-form-title">
                            {editingEventId ? 'Editar evento' : 'Novo evento'}
                        </h2>
                    </div>

                    <Button
                        type="button"
                        variant="ghost"
                        className="event-form-close"
                        onClick={onClose}
                        icon={<FiX aria-hidden="true" />}
                        aria-label="Fechar formulário"
                    >
                        Fechar
                    </Button>
                </header>

                <form className="event-form" onSubmit={onSubmit}>
                    <Input
                        label="Nome do evento"
                        type="text"
                        value={formData.title}
                        onChange={(event) => updateField('title', event.target.value)}
                        placeholder="Ex.: Consulta com cardiologista"
                        maxLength={120}
                        required
                    />

                    <label className="event-form-textarea">
                        Descrição
                        <textarea
                            value={formData.description}
                            onChange={(event) => updateField('description', event.target.value)}
                            placeholder="Adicione detalhes sobre seu compromisso..."
                            rows={3}
                            required
                        />
                    </label>

                    <div className="event-form-grid">
                        <label>
                            Categoria
                            <select
                                value={formData.category}
                                onChange={(event) =>
                                    updateField(
                                        'category',
                                        event.target.value as EventFormData['category']
                                    )
                                }
                                required
                            >
                                {categories.map((category) => (
                                    <option value={category.value} key={category.value}>
                                        {category.label}
                                    </option>
                                ))}
                            </select>
                        </label>

                        <Input
                            label="Data"
                            type="date"
                            value={formData.date}
                            onChange={(event) => updateField('date', event.target.value)}
                            required
                        />

                        <Input
                            label="Horário"
                            type="time"
                            value={formData.time}
                            onChange={(event) => updateField('time', event.target.value)}
                            required
                        />
                    </div>

                    <Input
                        label="Local"
                        type="text"
                        value={formData.location}
                        onChange={(event) => updateField('location', event.target.value)}
                        placeholder="Ex.: UBS do meu bairro"
                        maxLength={200}
                        required
                    />

                    <fieldset className="event-form-visibility">
                        <legend>Visibilidade do evento</legend>

                        <div className="event-form-visibility-options">
                            <label
                                className={
                                    formData.visibility === 'PUBLICO'
                                        ? 'event-visibility-option selected'
                                        : 'event-visibility-option'
                                }
                            >
                                <input
                                    type="radio"
                                    name="event-visibility"
                                    value="PUBLICO"
                                    checked={formData.visibility === 'PUBLICO'}
                                    onChange={() => updateField('visibility', 'PUBLICO')}
                                />

                                <FiGlobe aria-hidden="true" />
                                <strong>Público</strong>
                                <span>Visível para outros usuários.</span>
                            </label>

                            <label
                                className={
                                    formData.visibility === 'PRIVADO'
                                        ? 'event-visibility-option selected'
                                        : 'event-visibility-option'
                                }
                            >
                                <input
                                    type="radio"
                                    name="event-visibility"
                                    value="PRIVADO"
                                    checked={formData.visibility === 'PRIVADO'}
                                    onChange={() => updateField('visibility', 'PRIVADO')}
                                />

                                <FiLock aria-hidden="true" />
                                <strong>Privado</strong>
                                <span>Visível somente para você.</span>
                            </label>
                        </div>
                    </fieldset>

                    <div className="event-form-actions">
                        <Button
                            type="button"
                            variant="outline"
                            className="event-form-cancel"
                            onClick={onClose}
                            disabled={submitting}
                        >
                            Cancelar
                        </Button>

                        <Button
                            type="submit"
                            variant="primary"
                            className="event-form-submit"
                            disabled={
                                submitting ||
                                !formData.title.trim() ||
                                !formData.description.trim() ||
                                !formData.date ||
                                !formData.time ||
                                !formData.location.trim()
                            }
                        >
                            {submitting
                                ? 'Salvando...'
                                : editingEventId
                                  ? 'Salvar alterações'
                                  : 'Criar evento'}
                        </Button>
                    </div>
                </form>
            </section>
        </div>
    );
}
