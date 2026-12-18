import { useEffect, type FormEvent } from 'react';
import { FiGlobe, FiLock, FiX } from 'react-icons/fi';

import Button from '../../../../components/ui/Button/Button';
import Input from '../../../../components/ui/Input/Input';

import { categories } from '../../data/eventsData';

import type { EventCategory, EventFormData } from '../../types/events.types';

import './EventFormModal.css';

interface EventFormModalProps {
    isOpen: boolean;
    editingEventId: string | null;
    formData: EventFormData;
    onChange: (data: EventFormData) => void;
    onClose: () => void;
    onSubmit: (event: FormEvent<HTMLFormElement>) => void;
}

export default function EventFormModal({
    isOpen,
    editingEventId,
    formData,
    onChange,
    onClose,
    onSubmit,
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
                        maxLength={100}
                        required
                    />

                    <label className="event-form-textarea">
                        Descrição
                        <textarea
                            value={formData.description}
                            onChange={(event) => updateField('description', event.target.value)}
                            placeholder="Adicione detalhes sobre seu compromisso..."
                            rows={3}
                            maxLength={500}
                        />
                    </label>

                    <div className="event-form-grid">
                        <label>
                            Categoria
                            <select
                                value={formData.category}
                                onChange={(event) =>
                                    updateField('category', event.target.value as EventCategory)
                                }
                            >
                                {categories.map((category) => (
                                    <option value={category} key={category}>
                                        {category}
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
                        />
                    </div>

                    <Input
                        label="Local"
                        type="text"
                        value={formData.location}
                        onChange={(event) => updateField('location', event.target.value)}
                        placeholder="Ex.: UBS do meu bairro"
                    />

                    <fieldset className="event-form-visibility">
                        <legend>Visibilidade do evento</legend>

                        <div className="event-form-visibility-options">
                            <label
                                className={
                                    formData.visibility === 'PUBLIC'
                                        ? 'event-visibility-option selected'
                                        : 'event-visibility-option'
                                }
                            >
                                <input
                                    type="radio"
                                    name="event-visibility"
                                    value="PUBLIC"
                                    checked={formData.visibility === 'PUBLIC'}
                                    onChange={() => updateField('visibility', 'PUBLIC')}
                                />

                                <FiGlobe aria-hidden="true" />

                                <strong>Público</strong>

                                <span>Identificado como evento público.</span>
                            </label>

                            <label
                                className={
                                    formData.visibility === 'PRIVATE'
                                        ? 'event-visibility-option selected'
                                        : 'event-visibility-option'
                                }
                            >
                                <input
                                    type="radio"
                                    name="event-visibility"
                                    value="PRIVATE"
                                    checked={formData.visibility === 'PRIVATE'}
                                    onChange={() => updateField('visibility', 'PRIVATE')}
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
                        >
                            Cancelar
                        </Button>

                        <Button
                            type="submit"
                            variant="primary"
                            className="event-form-submit"
                            disabled={!formData.title.trim() || !formData.date}
                        >
                            {editingEventId ? 'Salvar alterações' : 'Criar evento'}
                        </Button>
                    </div>
                </form>
            </section>
        </div>
    );
}
