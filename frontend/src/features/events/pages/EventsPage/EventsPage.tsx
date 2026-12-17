import { useEffect, useMemo, useState } from 'react';
import type { FormEvent } from 'react';
import {
    FiArrowRight,
    FiCalendar,
    FiChevronLeft,
    FiChevronRight,
    FiClock,
    FiEdit2,
    FiGlobe,
    FiHeart,
    FiLock,
    FiMapPin,
    FiPlus,
    FiTrash2,
    FiX,
} from 'react-icons/fi';

import useDocumentTitle from '../../../../hooks/useDocumentTitle';
import './EventsPage.css';

type EventVisibility = 'PUBLIC' | 'PRIVATE';

type EventCategory =
    'Consulta médica' | 'Exames' | 'Vacinação' | 'Atividade física' | 'Autocuidado' | 'Outro';

interface UserEvent {
    id: string;
    title: string;
    description: string;
    category: EventCategory;
    date: string;
    time: string;
    location: string;
    visibility: EventVisibility;
}

interface HealthCampaign {
    id: string;
    title: string;
    description: string;
    startDate: string;
    endDate: string;
    category: string;
    color: string;
}

type EventFilter = 'all' | 'campaigns' | 'mine' | 'public';

const STORAGE_KEY = 'dario-user-events';

const categories: EventCategory[] = [
    'Consulta médica',
    'Exames',
    'Vacinação',
    'Atividade física',
    'Autocuidado',
    'Outro',
];

const campaigns: HealthCampaign[] = [
    {
        id: 'janeiro-branco',
        title: 'Janeiro Branco',
        description: 'Campanha de conscientização sobre saúde mental e emocional.',
        startDate: '2027-01-01',
        endDate: '2027-01-31',
        category: 'Saúde mental',
        color: 'campaign-lavender',
    },
    {
        id: 'fevereiro-roxo-laranja',
        title: 'Fevereiro Roxo e Laranja',
        description: 'Conscientização sobre lúpus, fibromialgia, Alzheimer e leucemia.',
        startDate: '2027-02-01',
        endDate: '2027-02-28',
        category: 'Conscientização',
        color: 'campaign-purple',
    },
    {
        id: 'marco-azul-marinho',
        title: 'Março Azul-Marinho',
        description: 'Campanha de conscientização sobre a prevenção do câncer colorretal.',
        startDate: '2027-03-01',
        endDate: '2027-03-31',
        category: 'Prevenção',
        color: 'campaign-blue',
    },
];

const weekdays = ['Seg', 'Ter', 'Qua', 'Qui', 'Sex', 'Sáb', 'Dom'];

function getLocalDateString(date: Date): string {
    const year = date.getFullYear();
    const month = String(date.getMonth() + 1).padStart(2, '0');
    const day = String(date.getDate()).padStart(2, '0');

    return `${year}-${month}-${day}`;
}

function parseDate(date: string): Date {
    const [year, month, day] = date.split('-').map(Number);

    return new Date(year, month - 1, day);
}

function formatDate(date: string): string {
    return parseDate(date).toLocaleDateString('pt-BR', {
        day: '2-digit',
        month: 'long',
        year: 'numeric',
    });
}

function formatMonth(date: Date): string {
    return date.toLocaleDateString('pt-BR', {
        month: 'long',
        year: 'numeric',
    });
}

function getInitialEvents(): UserEvent[] {
    try {
        const savedEvents = localStorage.getItem(STORAGE_KEY);

        if (!savedEvents) {
            return [];
        }

        const parsedEvents: unknown = JSON.parse(savedEvents);

        return Array.isArray(parsedEvents) ? (parsedEvents as UserEvent[]) : [];
    } catch {
        return [];
    }
}

function getEmptyForm(date: string): Omit<UserEvent, 'id'> {
    return {
        title: '',
        description: '',
        category: 'Outro',
        date,
        time: '',
        location: '',
        visibility: 'PRIVATE',
    };
}

export default function EventsPage() {
    useDocumentTitle('Eventos');

    const today = getLocalDateString(new Date());

    const [userEvents, setUserEvents] = useState<UserEvent[]>(getInitialEvents);
    const [currentMonth, setCurrentMonth] = useState(() => {
        const date = new Date();
        return new Date(date.getFullYear(), date.getMonth(), 1);
    });
    const [selectedDate, setSelectedDate] = useState(today);
    const [activeFilter, setActiveFilter] = useState<EventFilter>('all');
    const [isModalOpen, setIsModalOpen] = useState(false);
    const [editingEventId, setEditingEventId] = useState<string | null>(null);
    const [formData, setFormData] = useState<Omit<UserEvent, 'id'>>(getEmptyForm(today));

    useEffect(() => {
        localStorage.setItem(STORAGE_KEY, JSON.stringify(userEvents));
    }, [userEvents]);

    const filteredEvents = useMemo(() => {
        const sortedEvents = [...userEvents].sort((a, b) => {
            const dateComparison = a.date.localeCompare(b.date);

            return dateComparison !== 0 ? dateComparison : a.time.localeCompare(b.time);
        });

        if (activeFilter === 'campaigns') {
            return [];
        }

        if (activeFilter === 'public') {
            return sortedEvents.filter((event) => event.visibility === 'PUBLIC');
        }

        return sortedEvents;
    }, [userEvents, activeFilter]);

    const calendarDays = useMemo(() => {
        const year = currentMonth.getFullYear();
        const month = currentMonth.getMonth();

        const firstDay = new Date(year, month, 1);
        const lastDay = new Date(year, month + 1, 0);

        const startOffset = (firstDay.getDay() + 6) % 7;

        const days: (string | null)[] = [];

        for (let i = 0; i < startOffset; i++) {
            days.push(null);
        }

        for (let day = 1; day <= lastDay.getDate(); day++) {
            days.push(getLocalDateString(new Date(year, month, day)));
        }

        return days;
    }, [currentMonth]);

    const selectedDayEvents = useMemo(
        () => filteredEvents.filter((event) => event.date === selectedDate),
        [filteredEvents, selectedDate]
    );

    const visibleCampaigns = activeFilter === 'mine' || activeFilter === 'public' ? [] : campaigns;

    const upcomingEvents = useMemo(
        () => filteredEvents.filter((event) => event.date >= today),
        [filteredEvents, today]
    );

    function changeMonth(direction: number) {
        setCurrentMonth(
            (current) => new Date(current.getFullYear(), current.getMonth() + direction, 1)
        );
    }

    function openCreateModal(date = selectedDate) {
        setEditingEventId(null);
        setFormData(getEmptyForm(date));
        setIsModalOpen(true);
    }

    function openEditModal(event: UserEvent) {
        setEditingEventId(event.id);

        setFormData({
            title: event.title,
            description: event.description,
            category: event.category,
            date: event.date,
            time: event.time,
            location: event.location,
            visibility: event.visibility,
        });

        setIsModalOpen(true);
    }

    function closeModal() {
        setIsModalOpen(false);
        setEditingEventId(null);
    }

    function handleSubmit(event: FormEvent<HTMLFormElement>) {
        event.preventDefault();

        if (!formData.title.trim() || !formData.date) {
            return;
        }

        if (editingEventId) {
            setUserEvents((current) =>
                current.map((item) =>
                    item.id === editingEventId ? { ...formData, id: editingEventId } : item
                )
            );
        } else {
            const newEvent: UserEvent = {
                ...formData,
                id: `${Date.now()}`,
            };

            setUserEvents((current) => [...current, newEvent]);
        }

        setSelectedDate(formData.date);
        setCurrentMonth(() => {
            const date = parseDate(formData.date);
            return new Date(date.getFullYear(), date.getMonth(), 1);
        });

        closeModal();
    }

    function deleteEvent(eventId: string) {
        const confirmed = window.confirm('Tem certeza de que deseja excluir este evento?');

        if (!confirmed) {
            return;
        }

        setUserEvents((current) => current.filter((event) => event.id !== eventId));
    }

    function getEventsForDay(date: string): UserEvent[] {
        return filteredEvents.filter((event) => event.date === date);
    }

    function getCampaignsForDay(date: string): HealthCampaign[] {
        return campaigns.filter(
            (campaign) => date >= campaign.startDate && date <= campaign.endDate
        );
    }

    function isToday(date: string): boolean {
        return date === today;
    }

    function renderEventCard(event: UserEvent) {
        return (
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
                        onClick={() => openEditModal(event)}
                    >
                        <FiEdit2 />
                    </button>

                    <button
                        type="button"
                        aria-label={`Excluir ${event.title}`}
                        onClick={() => deleteEvent(event.id)}
                    >
                        <FiTrash2 />
                    </button>
                </div>
            </article>
        );
    }

    return (
        <div className="events-page">
            <header className="events-header">
                <div>
                    <h1>Seus compromissos</h1>

                    <p>Acompanhe campanhas de saúde e organize seus compromissos de autocuidado.</p>
                </div>

                <button
                    type="button"
                    className="events-create-button"
                    onClick={() => openCreateModal()}
                >
                    <FiPlus />
                    Adicionar evento
                </button>
            </header>

            {visibleCampaigns.length > 0 && (
                <section className="campaigns-section">
                    <div className="events-section-heading">
                        <div>
                            <h2>Campanhas de saúde</h2>

                            <p>Conheça iniciativas que incentivam a prevenção e o cuidado.</p>
                        </div>

                        <FiHeart className="section-heading-icon" />
                    </div>

                    <div className="campaigns-grid">
                        {visibleCampaigns.map((campaign) => (
                            <article
                                className={`campaign-card ${campaign.color}`}
                                key={campaign.id}
                            >
                                <div className="campaign-card-top">
                                    <span>{campaign.category}</span>
                                    <FiHeart />
                                </div>

                                <h3>{campaign.title}</h3>

                                <p>{campaign.description}</p>

                                <span className="campaign-period">
                                    {formatDate(campaign.startDate)}
                                    {' até '}
                                    {formatDate(campaign.endDate)}
                                </span>

                                <span className="campaign-demo-label">Campanha demonstrativa</span>
                            </article>
                        ))}
                    </div>
                </section>
            )}

            <div className="events-filters">
                <button
                    type="button"
                    className={activeFilter === 'all' ? 'active' : ''}
                    onClick={() => setActiveFilter('all')}
                >
                    Todos
                </button>

                <button
                    type="button"
                    className={activeFilter === 'campaigns' ? 'active' : ''}
                    onClick={() => setActiveFilter('campaigns')}
                >
                    Campanhas
                </button>

                <button
                    type="button"
                    className={activeFilter === 'mine' ? 'active' : ''}
                    onClick={() => setActiveFilter('mine')}
                >
                    Meus eventos
                </button>

                <button
                    type="button"
                    className={activeFilter === 'public' ? 'active' : ''}
                    onClick={() => setActiveFilter('public')}
                >
                    Públicos
                </button>
            </div>

            <div className="events-layout">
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
                                onClick={() => changeMonth(-1)}
                            >
                                <FiChevronLeft />
                            </button>

                            <button
                                type="button"
                                aria-label="Próximo mês"
                                onClick={() => changeMonth(1)}
                            >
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
                                        isToday(date) ? 'today' : '',
                                        hasEvents ? 'has-events' : '',
                                    ]
                                        .filter(Boolean)
                                        .join(' ')}
                                    onClick={() => setSelectedDate(date)}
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

                <section className="selected-day-card">
                    <div className="selected-day-header">
                        <div>
                            <span className="events-eyebrow">AGENDA</span>

                            <h2>{formatDate(selectedDate)}</h2>
                        </div>

                        <button
                            type="button"
                            aria-label="Adicionar evento nesta data"
                            onClick={() => openCreateModal(selectedDate)}
                        >
                            <FiPlus />
                        </button>
                    </div>

                    <div className="selected-day-content">
                        {selectedDayEvents.map(renderEventCard)}

                        {activeFilter !== 'mine' &&
                            activeFilter !== 'public' &&
                            campaigns
                                .filter(
                                    (campaign) =>
                                        selectedDate >= campaign.startDate &&
                                        selectedDate <= campaign.endDate
                                )
                                .map((campaign) => (
                                    <article
                                        className={`selected-campaign ${campaign.color}`}
                                        key={campaign.id}
                                    >
                                        <FiHeart />

                                        <div>
                                            <h4>{campaign.title}</h4>
                                            <p>{campaign.description}</p>
                                        </div>
                                    </article>
                                ))}

                        {selectedDayEvents.length === 0 &&
                            !(
                                activeFilter !== 'mine' &&
                                activeFilter !== 'public' &&
                                campaigns.some(
                                    (campaign) =>
                                        selectedDate >= campaign.startDate &&
                                        selectedDate <= campaign.endDate
                                )
                            ) && (
                                <div className="empty-day">
                                    <FiCalendar />

                                    <h3>Nenhum evento por aqui</h3>

                                    <p>Que tal adicionar um compromisso para esse dia?</p>

                                    <button
                                        type="button"
                                        onClick={() => openCreateModal(selectedDate)}
                                    >
                                        <FiPlus />
                                        Adicionar evento
                                    </button>
                                </div>
                            )}
                    </div>
                </section>
            </div>

            <section className="upcoming-events-section">
                <div className="events-section-heading">
                    <div>
                        <span className="events-eyebrow">NÃO ESQUEÇA</span>

                        <h2>Próximos compromissos</h2>

                        <p>Seus eventos cadastrados a partir de hoje.</p>
                    </div>

                    <FiArrowRight className="section-heading-icon" />
                </div>

                {upcomingEvents.length > 0 ? (
                    <div className="upcoming-events-list">
                        {upcomingEvents.slice(0, 5).map((event) => (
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
                                    onClick={() => openEditModal(event)}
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

            {isModalOpen && (
                <div
                    className="event-modal-overlay"
                    onMouseDown={(event) => {
                        if (event.target === event.currentTarget) {
                            closeModal();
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

                            <button type="button" aria-label="Fechar" onClick={closeModal}>
                                <FiX />
                            </button>
                        </div>

                        <form onSubmit={handleSubmit}>
                            <label htmlFor="event-title">Nome do evento</label>

                            <input
                                id="event-title"
                                type="text"
                                placeholder="Ex.: Consulta com cardiologista"
                                value={formData.title}
                                onChange={(event) =>
                                    setFormData((current) => ({
                                        ...current,
                                        title: event.target.value,
                                    }))
                                }
                                required
                            />

                            <label htmlFor="event-description">Descrição</label>

                            <textarea
                                id="event-description"
                                placeholder="Adicione detalhes sobre seu compromisso..."
                                value={formData.description}
                                onChange={(event) =>
                                    setFormData((current) => ({
                                        ...current,
                                        description: event.target.value,
                                    }))
                                }
                                rows={3}
                            />

                            <label htmlFor="event-category">Categoria</label>

                            <select
                                id="event-category"
                                value={formData.category}
                                onChange={(event) =>
                                    setFormData((current) => ({
                                        ...current,
                                        category: event.target.value as EventCategory,
                                    }))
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
                                        onChange={(event) =>
                                            setFormData((current) => ({
                                                ...current,
                                                date: event.target.value,
                                            }))
                                        }
                                        required
                                    />
                                </div>

                                <div>
                                    <label htmlFor="event-time">Horário</label>

                                    <input
                                        id="event-time"
                                        type="time"
                                        value={formData.time}
                                        onChange={(event) =>
                                            setFormData((current) => ({
                                                ...current,
                                                time: event.target.value,
                                            }))
                                        }
                                    />
                                </div>
                            </div>

                            <label htmlFor="event-location">Local</label>

                            <input
                                id="event-location"
                                type="text"
                                placeholder="Ex.: UBS do meu bairro"
                                value={formData.location}
                                onChange={(event) =>
                                    setFormData((current) => ({
                                        ...current,
                                        location: event.target.value,
                                    }))
                                }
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
                                            onChange={() =>
                                                setFormData((current) => ({
                                                    ...current,
                                                    visibility: 'PRIVATE',
                                                }))
                                            }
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
                                            onChange={() =>
                                                setFormData((current) => ({
                                                    ...current,
                                                    visibility: 'PUBLIC',
                                                }))
                                            }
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
                                <button
                                    type="button"
                                    className="event-cancel-button"
                                    onClick={closeModal}
                                >
                                    Cancelar
                                </button>

                                <button type="submit" className="event-save-button">
                                    {editingEventId ? 'Salvar alterações' : 'Criar evento'}
                                </button>
                            </div>
                        </form>
                    </section>
                </div>
            )}
        </div>
    );
}
