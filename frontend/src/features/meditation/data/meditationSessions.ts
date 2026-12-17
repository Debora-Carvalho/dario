export interface MeditationSession {
    id: string;
    title: string;
    description: string;
    duration: number;
    durationLabel: string;
    instruction: string;
}

export const meditationSessions: MeditationSession[] = [
    {
        id: 'breathe-relax',
        title: 'Respire e relaxe',
        description: 'Desacelere, alivie a tensão e encontre um momento de tranquilidade.',
        duration: 3,
        durationLabel: '3 minutos',
        instruction: 'Uma pausa rápida para respirar e relaxar.',
    },
    {
        id: 'start-the-day',
        title: 'Comece bem o dia',
        description: 'Desperte sua atenção e prepare-se para um dia mais leve.',
        duration: 5,
        durationLabel: '5 minutos',
        instruction: 'Comece o dia com calma e presença.',
    },
    {
        id: 'mindful-break',
        title: 'Pausa consciente',
        description: 'Afaste-se da correria e dedique alguns minutos ao momento presente.',
        duration: 5,
        durationLabel: '5 minutos',
        instruction: 'Permita-se fazer uma pausa.',
    },
    {
        id: 'moment-of-peace',
        title: 'Momento de tranquilidade',
        description: 'Reserve um tempo maior para relaxar e cuidar de si.',
        duration: 10,
        durationLabel: '10 minutos',
        instruction: 'Um momento especial para desacelerar.',
    },
];
