import { useMemo, useState, type FormEvent } from 'react';
import { FiPlus } from 'react-icons/fi';

import useDocumentTitle from '../../../../hooks/useDocumentTitle';
import useAuth from '../../../../hooks/useAuth';
import useToast from '../../../../hooks/useToast';

import {
    CampaignsSection,
    EventsCalendar,
    EventsFilters,
    SelectedDayPanel,
    UpcomingEvents,
} from '../../components/EventsPageSections';

import EventFormModal from '../../components/EventFormModal/EventFormModal';

import { getEmptyForm, getLocalDateString } from '../../data/eventsData';

import eventService from '../../../../services/eventService';
import useEvents from '../../../../hooks/useEvents';

import type {
    CreateEventRequest,
    EventFilter,
    EventFormData,
    UserEvent,
} from '../../../../types/events.types';

import './EventsPage.css';

export default function EventsPage() {
    useDocumentTitle('Eventos');

    const { usuario } = useAuth();
    const { success, error: showError } = useToast();

    const today = getLocalDateString(new Date());

    const [currentMonth, setCurrentMonth] = useState(() => {
        const date = new Date();
        return new Date(date.getFullYear(), date.getMonth(), 1);
    });

    const [selectedDate, setSelectedDate] = useState(today);
    const [activeFilter, setActiveFilter] = useState<EventFilter>('all');
    const [isModalOpen, setIsModalOpen] = useState(false);
    const [editingEventId, setEditingEventId] = useState<number | null>(null);
    const [formData, setFormData] = useState<EventFormData>(getEmptyForm(today));
    const [submitting, setSubmitting] = useState(false);

    const inicioMes = getLocalDateString(currentMonth);
    const fimMes = getLocalDateString(
        new Date(currentMonth.getFullYear(), currentMonth.getMonth() + 1, 0)
    );

    const { events, campaigns, loading, error, recarregar } = useEvents(
        usuario?.id,
        inicioMes,
        fimMes
    );

    const filteredEvents = useMemo(() => {
        if (activeFilter === 'campaigns') {
            return [];
        }

        if (activeFilter === 'mine') {
            return events.filter((event) => event.isOwner);
        }

        if (activeFilter === 'public') {
            return events.filter((event) => event.visibility === 'PUBLICO');
        }

        return events;
    }, [events, activeFilter]);

    const visibleCampaigns = activeFilter === 'mine' || activeFilter === 'public' ? [] : campaigns;

    const calendarDays = useMemo(() => {
        const year = currentMonth.getFullYear();
        const month = currentMonth.getMonth();

        const firstDay = new Date(year, month, 1);
        const lastDay = new Date(year, month + 1, 0);
        const startOffset = (firstDay.getDay() + 6) % 7;

        const days: (string | null)[] = [];

        for (let index = 0; index < startOffset; index++) {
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

    const upcomingEvents = useMemo(
        () => filteredEvents.filter((event) => event.date >= today),
        [filteredEvents, today]
    );

    console.table(
        upcomingEvents.map((event) => ({
            id: event.id,
            title: event.title,
            date: event.date,
            time: event.time,
            category: event.category,
        }))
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
        if (!event.isOwner) {
            return;
        }

        setEditingEventId(event.id);

        setFormData({
            title: event.title,
            description: event.description,
            category: event.categoryValue,
            date: event.date,
            time: event.time,
            location: event.location,
            visibility: event.visibility,
        });

        setIsModalOpen(true);
    }

    function closeModal() {
        if (submitting) {
            return;
        }

        setIsModalOpen(false);
        setEditingEventId(null);
    }

    async function handleSubmit(event: FormEvent<HTMLFormElement>) {
        event.preventDefault();

        if (!usuario?.id || submitting) {
            return;
        }

        const dados: CreateEventRequest = {
            titulo: formData.title.trim(),
            descricao: formData.description.trim(),
            categoria: formData.category,
            data: formData.date,
            horario: formData.time,
            localEvento: formData.location.trim(),
            visibilidade: formData.visibility,
        };

        setSubmitting(true);

        try {
            if (editingEventId !== null) {
                await eventService.atualizar(usuario.id, editingEventId, dados);
                success('Evento atualizado com sucesso.');
            } else {
                await eventService.criar(usuario.id, dados);
                success('Evento cadastrado com sucesso.');
            }

            setSelectedDate(formData.date);

            const date = new Date(`${formData.date}T00:00:00`);
            setCurrentMonth(new Date(date.getFullYear(), date.getMonth(), 1));

            setIsModalOpen(false);
            setEditingEventId(null);

            await recarregar();
        } catch {
            showError(
                editingEventId !== null
                    ? 'Não foi possível atualizar o evento.'
                    : 'Não foi possível cadastrar o evento.'
            );
        } finally {
            setSubmitting(false);
        }
    }

    async function deleteEvent(eventId: number) {
        if (!usuario?.id) {
            return;
        }

        const confirmed = window.confirm('Tem certeza de que deseja excluir este evento?');

        if (!confirmed) {
            return;
        }

        try {
            await eventService.excluir(usuario.id, eventId);
            success('Evento excluído com sucesso.');
            await recarregar();
        } catch {
            showError('Não foi possível excluir o evento.');
        }
    }

    function getEventsForDay(date: string) {
        return filteredEvents.filter((event) => event.date === date);
    }

    function getCampaignsForDay(date: string) {
        if (activeFilter === 'mine' || activeFilter === 'public') {
            return [];
        }

        return campaigns.filter(
            (campaign) => date >= campaign.startDate && date <= campaign.endDate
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
                    <FiPlus aria-hidden="true" />
                    Adicionar evento
                </button>
            </header>

            <CampaignsSection visibleCampaigns={visibleCampaigns} />

            <EventsFilters activeFilter={activeFilter} onChange={setActiveFilter} />

            {error && (
                <div className="events-feedback" role="alert">
                    <p>{error}</p>
                    <button type="button" onClick={() => void recarregar()}>
                        Tentar novamente
                    </button>
                </div>
            )}

            {loading ? (
                <div className="events-loading" role="status">
                    Carregando eventos e campanhas...
                </div>
            ) : (
                <>
                    <div className="events-layout">
                        <EventsCalendar
                            currentMonth={currentMonth}
                            calendarDays={calendarDays}
                            selectedDate={selectedDate}
                            today={today}
                            activeFilter={activeFilter}
                            onMonthChange={changeMonth}
                            onDateSelect={setSelectedDate}
                            getEventsForDay={getEventsForDay}
                            getCampaignsForDay={getCampaignsForDay}
                        />

                        <SelectedDayPanel
                            selectedDate={selectedDate}
                            events={selectedDayEvents}
                            visibleCampaigns={visibleCampaigns}
                            onAdd={() => openCreateModal(selectedDate)}
                            onEdit={openEditModal}
                            onDelete={deleteEvent}
                        />
                    </div>

                    <UpcomingEvents events={upcomingEvents} onEdit={openEditModal} />
                </>
            )}

            <EventFormModal
                isOpen={isModalOpen}
                editingEventId={editingEventId}
                formData={formData}
                onChange={setFormData}
                onClose={closeModal}
                onSubmit={handleSubmit}
                submitting={submitting}
            />
        </div>
    );
}
