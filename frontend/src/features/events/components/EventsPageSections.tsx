import type { FormEvent } from 'react';
import {
    FiArrowRight,
    FiCalendar,
    FiChevronLeft,
    FiChevronRight,
    FiClock,
    FiEdit2,
    FiGlobe,
    FiLock,
    FiMapPin,
    FiPlus,
    FiTrash2,
    FiX,
} from 'react-icons/fi';

import { categories, formatDate, formatMonth, parseDate, weekdays } from '../data/eventsData';

import type {
    EventCategory,
    EventFilter,
    EventFormData,
    HealthCampaign,
    UserEvent,
} from '../types/events.types';

interface CampaignIndicatorProps {
    color: string;
}

export function CampaignIndicator({ color }: CampaignIndicatorProps) {
    return (
        <span
            className="campaign-indicator"
            style={{ backgroundColor: color }}
            aria-label="Indicador da campanha"
            role="img"
        />
    );
}

interface CampaignsSectionProps {
    visibleCampaigns: HealthCampaign[];
}

export function CampaignsSection({ visibleCampaigns }: CampaignsSectionProps) {
    if (visibleCampaigns.length === 0) {
        return null;
    }

    return (
        <section className="campaigns-section">
            <div className="events-section-heading">
                <div>
                    <h2>Campanhas de saúde</h2>
                    <p>Conheça iniciativas que incentivam a prevenção e o cuidado.</p>
                </div>
            </div>

            <div className="campaigns-grid">
                {visibleCampaigns.map((campaign) => (
                    <article className="campaign-card" key={campaign.id}>
                        <div className="campaign-card-top">
                            <span>{campaign.category}</span>
                            <CampaignIndicator color={campaign.ribbonColor} />
                        </div>

                        <h3>{campaign.title}</h3>

                        <p>{campaign.description}</p>

                        <span className="campaign-period">
                            {formatDate(campaign.startDate)}
                            {' até '}
                            {formatDate(campaign.endDate)}
                        </span>
                    </article>
                ))}
            </div>
        </section>
    );
}

interface EventsFiltersProps {
    activeFilter: EventFilter;
    onChange: (filter: EventFilter) => void;
}

export function EventsFilters({ activeFilter, onChange }: EventsFiltersProps) {
    const filters: { label: string; value: EventFilter }[] = [
        { label: 'Todos', value: 'all' },
        { label: 'Campanhas', value: 'campaigns' },
        { label: 'Meus eventos', value: 'mine' },
        { label: 'Públicos', value: 'public' },
    ];

    return (
        <div className="events-filters">
            {filters.map((filter) => (
                <button
                    type="button"
                    key={filter.value}
                    className={activeFilter === filter.value ? 'active' : ''}
                    onClick={() => onChange(filter.value)}
                >
                    {filter.label}
                </button>
            ))}
        </div>
    );
}

interface EventsCalendarProps {
    currentMonth: Date;
    calendarDays: (string | null)[];
    selectedDate: string;
    today: string;
    activeFilter: EventFilter;
    onMonthChange: (direction: number) => void;
    onDateSelect: (date: string) => void;
    getEventsForDay: (date: string) => UserEvent[];
    getCampaignsForDay: (date: string) => HealthCampaign[];
}

export function EventsCalendar({
    currentMonth,
    calendarDays,
    selectedDate,
    today,
    activeFilter,
    onMonthChange,
    onDateSelect,
    getEventsForDay,
    getCampaignsForDay,
}: EventsCalendarProps) {
    return (
        <section className="calendar-card">
            <div className="calendar-header">
                <div>
                    <span className="events-eyebrow">ORGANIZE SUA ROTINA</span>

                    <h2>{formatMonth(currentMonth)}</h2>
                </div>

                <div className="calendar-navigation">
                    <button
                        type="button"
                        aria-label="Mês anterior"
                        onClick={() => onMonthChange(-1)}
                    >
                        <FiChevronLeft />
                    </button>

                    <button type="button" aria-label="Próximo mês" onClick={() => onMonthChange(1)}>
                        <FiChevronRight />
                    </button>
                </div>
            </div>

            <div className="calendar-grid">
                {weekdays.map((weekday) => (
                    <span className="calendar-weekday" key={weekday}>
                        {weekday}
                    </span>
                ))}

                {calendarDays.map((date, index) => {
                    if (!date) {
                        return <span className="calendar-empty" key={`empty-${index}`} />;
                    }

                    const dayEvents = getEventsForDay(date);
                    const dayCampaigns = getCampaignsForDay(date);

                    const hasEvents =
                        dayEvents.length > 0 ||
                        (activeFilter !== 'mine' &&
                            activeFilter !== 'public' &&
                            dayCampaigns.length > 0);

                    return (
                        <button
                            type="button"
                            key={date}
                            className={[
                                'calendar-day',
                                selectedDate === date ? 'selected' : '',
                                today === date ? 'today' : '',
                                hasEvents ? 'has-events' : '',
                            ]
                                .filter(Boolean)
                                .join(' ')}
                            onClick={() => onDateSelect(date)}
                            aria-label={formatDate(date)}
                            aria-pressed={selectedDate === date}
                        >
                            <span>{parseDate(date).getDate()}</span>

                            {hasEvents && <span className="calendar-day-indicator" />}
                        </button>
                    );
                })}
            </div>

            <div className="calendar-legend">
                <span>
                    <i className="legend-today" />
                    Hoje
                </span>

                <span>
                    <i className="legend-event" />
                    Eventos e campanhas
                </span>
            </div>
        </section>
    );
}

interface SelectedDayPanelProps {
    selectedDate: string;
    events: UserEvent[];
    visibleCampaigns: HealthCampaign[];
    onAdd: () => void;
    onEdit: (event: UserEvent) => void;
    onDelete: (id: string) => void;
}

export function SelectedDayPanel({
    selectedDate,
    events,
    visibleCampaigns,
    onAdd,
    onEdit,
    onDelete,
}: SelectedDayPanelProps) {
    const dayCampaigns = visibleCampaigns.filter(
        (campaign) => selectedDate >= campaign.startDate && selectedDate <= campaign.endDate
    );

    return (
        <section className="selected-day-card">
            <div className="selected-day-header">
                <div>
                    <span className="events-eyebrow">AGENDA</span>
                    <h2>{formatDate(selectedDate)}</h2>
                </div>

                <button type="button" aria-label="Adicionar evento nesta data" onClick={onAdd}>
                    <FiPlus />
                </button>
            </div>

            <div className="selected-day-content">
                {events.map((event) => (
                    <article className="event-item" key={event.id}>
                        <div className="event-item-icon">
                            <FiCalendar />
                        </div>

                        <div className="event-item-content">
                            <h4>{event.title}</h4>

                            <span className="event-item-category">{event.category}</span>

                            {event.description && <p>{event.description}</p>}

                            <div className="event-item-details">
                                <span>
                                    <FiClock />
                                    {event.time || 'Horário não definido'}
                                </span>

                                {event.location && (
                                    <span>
                                        <FiMapPin />
                                        {event.location}
                                    </span>
                                )}

                                <span>
                                    {event.visibility === 'PUBLIC' ? <FiGlobe /> : <FiLock />}
                                    {event.visibility === 'PUBLIC' ? 'Público' : 'Privado'}
                                </span>
                            </div>
                        </div>

                        <div className="event-item-actions">
                            <button
                                type="button"
                                aria-label={`Editar ${event.title}`}
                                onClick={() => onEdit(event)}
                            >
                                <FiEdit2 />
                            </button>

                            <button
                                type="button"
                                aria-label={`Excluir ${event.title}`}
                                onClick={() => onDelete(event.id)}
                            >
                                <FiTrash2 />
                            </button>
                        </div>
                    </article>
                ))}

                {dayCampaigns.map((campaign) => (
                    <article className="selected-campaign" key={campaign.id}>
                        <CampaignIndicator color={campaign.ribbonColor} />

                        <div>
                            <h4>{campaign.title}</h4>
                            <p>{campaign.description}</p>
                        </div>
                    </article>
                ))}

                {events.length === 0 && dayCampaigns.length === 0 && (
                    <div className="empty-day">
                        <FiCalendar />

                        <h3>Nenhum evento por aqui</h3>

                        <p>Que tal adicionar um compromisso para esse dia?</p>

                        <button type="button" onClick={onAdd}>
                            <FiPlus />
                            Adicionar evento
                        </button>
                    </div>
                )}
            </div>
        </section>
    );
}

interface UpcomingEventsProps {
    events: UserEvent[];
    onEdit: (event: UserEvent) => void;
}

export function UpcomingEvents({ events, onEdit }: UpcomingEventsProps) {
    return (
        <section className="upcoming-events-section">
            <div className="events-section-heading">
                <div>
                    <span className="events-eyebrow">NÃO ESQUEÇA</span>
                    <h2>Próximos compromissos</h2>
                    <p>Seus eventos cadastrados a partir de hoje.</p>
                </div>

                <FiArrowRight className="section-heading-icon" />
            </div>

            {events.length > 0 ? (
                <div className="upcoming-events-list">
                    {events.slice(0, 5).map((event) => (
                        <div key={event.id}>
                            <div className="upcoming-event-date">
                                <strong>{parseDate(event.date).getDate()}</strong>

                                <span>
                                    {parseDate(event.date).toLocaleDateString('pt-BR', {
                                        month: 'short',
                                    })}
                                </span>
                            </div>

                            <div className="upcoming-event-info">
                                <h3>{event.title}</h3>
                                <span>{event.category}</span>
                            </div>

                            <button
                                type="button"
                                aria-label={`Editar ${event.title}`}
                                onClick={() => onEdit(event)}
                            >
                                <FiEdit2 />
                            </button>
                        </div>
                    ))}
                </div>
            ) : (
                <div className="upcoming-events-empty">
                    <FiCalendar />
                    <p>Você ainda não possui compromissos cadastrados.</p>
                </div>
            )}
        </section>
    );
}

interface EventModalProps {
    isOpen: boolean;
    editingEventId: string | null;
    formData: EventFormData;
    onChange: (data: EventFormData) => void;
    onClose: () => void;
    onSubmit: (event: FormEvent<HTMLFormElement>) => void;
}

export function EventModal({
    isOpen,
    editingEventId,
    formData,
    onChange,
    onClose,
    onSubmit,
}: EventModalProps) {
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
            className="event-modal-overlay"
            onMouseDown={(event) => {
                if (event.target === event.currentTarget) {
                    onClose();
                }
            }}
        >
            <section
                className="event-modal"
                role="dialog"
                aria-modal="true"
                aria-labelledby="event-modal-title"
            >
                <div className="event-modal-header">
                    <div>
                        <span className="events-eyebrow">SUA AGENDA</span>

                        <h2 id="event-modal-title">
                            {editingEventId ? 'Editar evento' : 'Novo evento'}
                        </h2>
                    </div>

                    <button type="button" aria-label="Fechar" onClick={onClose}>
                        <FiX />
                    </button>
                </div>

                <form onSubmit={onSubmit}>
                    <label htmlFor="event-title">Nome do evento</label>

                    <input
                        id="event-title"
                        type="text"
                        placeholder="Ex.: Consulta com cardiologista"
                        value={formData.title}
                        onChange={(event) => updateField('title', event.target.value)}
                        required
                    />

                    <label htmlFor="event-description">Descrição</label>

                    <textarea
                        id="event-description"
                        placeholder="Adicione detalhes sobre seu compromisso..."
                        value={formData.description}
                        onChange={(event) => updateField('description', event.target.value)}
                        rows={3}
                    />

                    <label htmlFor="event-category">Categoria</label>

                    <select
                        id="event-category"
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

                    <div className="event-form-row">
                        <div>
                            <label htmlFor="event-date">Data</label>

                            <input
                                id="event-date"
                                type="date"
                                value={formData.date}
                                onChange={(event) => updateField('date', event.target.value)}
                                required
                            />
                        </div>

                        <div>
                            <label htmlFor="event-time">Horário</label>

                            <input
                                id="event-time"
                                type="time"
                                value={formData.time}
                                onChange={(event) => updateField('time', event.target.value)}
                            />
                        </div>
                    </div>

                    <label htmlFor="event-location">Local</label>

                    <input
                        id="event-location"
                        type="text"
                        placeholder="Ex.: UBS do meu bairro"
                        value={formData.location}
                        onChange={(event) => updateField('location', event.target.value)}
                    />

                    <fieldset className="event-visibility-field">
                        <legend>Visibilidade do evento</legend>

                        <div className="event-visibility-options">
                            <label>
                                <input
                                    type="radio"
                                    name="visibility"
                                    value="PRIVATE"
                                    checked={formData.visibility === 'PRIVATE'}
                                    onChange={() => updateField('visibility', 'PRIVATE')}
                                />

                                <FiLock />

                                <span>
                                    <strong>Privado</strong>
                                    <small>Visível somente para você.</small>
                                </span>
                            </label>

                            <label>
                                <input
                                    type="radio"
                                    name="visibility"
                                    value="PUBLIC"
                                    checked={formData.visibility === 'PUBLIC'}
                                    onChange={() => updateField('visibility', 'PUBLIC')}
                                />

                                <FiGlobe />

                                <span>
                                    <strong>Público</strong>
                                    <small>Identificado como evento público.</small>
                                </span>
                            </label>
                        </div>
                    </fieldset>

                    <div className="event-modal-actions">
                        <button type="button" className="event-cancel-button" onClick={onClose}>
                            Cancelar
                        </button>

                        <button type="submit" className="event-save-button">
                            {editingEventId ? 'Salvar alterações' : 'Criar evento'}
                        </button>
                    </div>
                </form>
            </section>
        </div>
    );
}
