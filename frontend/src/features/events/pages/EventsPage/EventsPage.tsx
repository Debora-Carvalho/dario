import { useEffect, useMemo, useState, type FormEvent } from 'react';
import { FiPlus } from 'react-icons/fi';

import useDocumentTitle from '../../../../hooks/useDocumentTitle';

import {
    CampaignsSection,
    EventsCalendar,
    EventsFilters,
    SelectedDayPanel,
    UpcomingEvents,
} from '../../components/EventsPageSections';

import EventFormModal from '../../components/EventFormModal/EventFormModal';

import {
    campaigns,
    getEmptyForm,
    getInitialEvents,
    getLocalDateString,
    STORAGE_KEY,
} from '../../data/eventsData';

import type { EventFilter, EventFormData, UserEvent } from '../../types/events.types';

import './EventsPage.css';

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
    const [formData, setFormData] = useState<EventFormData>(getEmptyForm(today));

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

        const date = new Date(`${formData.date}T00:00:00`);

        setCurrentMonth(new Date(date.getFullYear(), date.getMonth(), 1));

        closeModal();
    }

    function deleteEvent(eventId: string) {
        const confirmed = window.confirm('Tem certeza de que deseja excluir este evento?');

        if (!confirmed) {
            return;
        }

        setUserEvents((current) => current.filter((event) => event.id !== eventId));
    }

    function getEventsForDay(date: string) {
        return filteredEvents.filter((event) => event.date === date);
    }

    function getCampaignsForDay(date: string) {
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

            <EventFormModal
                isOpen={isModalOpen}
                editingEventId={editingEventId}
                formData={formData}
                onChange={setFormData}
                onClose={closeModal}
                onSubmit={handleSubmit}
            />
        </div>
    );
}
