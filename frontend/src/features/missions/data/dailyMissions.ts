import sprintingDoodle from '../../../assets/illustrations/light/SprintingDoodle.svg';
import readingDoodle from '../../../assets/illustrations/light/ReadingSideDoodle.svg';
import doogieDoodle from '../../../assets/illustrations/light/DoogieDoodle.svg';
import swingingDoodle from '../../../assets/illustrations/light/SwingingDoodle.svg';
import coffeeDoddle from '../../../assets/illustrations/light/CoffeeDoddle.svg';

export type DailyMissionCategory = 'exercise' | 'selfcare' | 'nutrition' | 'hydration';

export type DailyMissionStatus = 'pending' | 'skipped' | 'partial' | 'completed';

export interface DailyMission {
    id: string;
    category: DailyMissionCategory;
    title: string;
    description: string;
    xp: number;
    image: string;
    imageAlt: string;
    status: DailyMissionStatus;
}

export const CATEGORY_INFO = {
    exercise: {
        label: 'Exercício',
        color: '#477B58',
    },
    selfcare: {
        label: 'Autocuidado',
        color: '#B68A42',
    },
    nutrition: {
        label: 'Alimentação',
        color: '#C66B5D',
    },
    hydration: {
        label: 'Hidratação',
        color: '#55799A',
    },
};

const MISSION_OPTIONS: Record<DailyMissionCategory, Omit<DailyMission, 'status'>[]> = {
    exercise: [
        {
            id: 'walk-30',
            category: 'exercise',
            title: 'Caminhe por 30 minutos',
            description: 'Faça uma caminhada no seu ritmo e aproveite para movimentar o corpo.',
            xp: 40,
            image: sprintingDoodle,
            imageAlt: 'Ilustração de uma pessoa correndo',
        },
        {
            id: 'pushups-10',
            category: 'exercise',
            title: 'Faça 10 flexões',
            description: 'Experimente fazer dez flexões, respeitando seus limites.',
            xp: 25,
            image: sprintingDoodle,
            imageAlt: 'Ilustração de uma pessoa se movimentando',
        },
        {
            id: 'squats-15',
            category: 'exercise',
            title: 'Faça 15 agachamentos',
            description: 'Reserve alguns minutos para realizar quinze agachamentos no seu ritmo.',
            xp: 25,
            image: sprintingDoodle,
            imageAlt: 'Ilustração de uma pessoa se exercitando',
        },
    ],
    selfcare: [
        {
            id: 'watch-movie',
            category: 'selfcare',
            title: 'Assista a um filme ou episódio',
            description: 'Separe um momento do dia para assistir a algo de que você gosta.',
            xp: 20,
            image: readingDoodle,
            imageAlt: 'Ilustração de uma pessoa lendo',
        },
        {
            id: 'tea-break',
            category: 'selfcare',
            title: 'Faça uma pausa de 30 minutos',
            description: 'Desacelere um pouco e aproveite um chá ou café com tranquilidade.',
            xp: 20,
            image: coffeeDoddle,
            imageAlt: 'Ilustração de uma pessoa em um momento de descanso',
        },
        {
            id: 'read-book',
            category: 'selfcare',
            title: 'Leia 10 páginas de um livro',
            description: 'Escolha um livro de que você goste e reserve um tempo para a leitura.',
            xp: 25,
            image: readingDoodle,
            imageAlt: 'Ilustração de uma pessoa lendo',
        },
        {
            id: 'play-pet',
            category: 'selfcare',
            title: 'Brinque com seu pet por 10 minutos',
            description: 'Aproveite um momento divertido ao lado do seu companheiro.',
            xp: 25,
            image: doogieDoodle,
            imageAlt: 'Ilustração de uma pessoa com um cachorro',
        },
    ],
    nutrition: [
        {
            id: 'prepare-salad',
            category: 'nutrition',
            title: 'Prepare uma salada',
            description: 'Monte uma salada com ingredientes que você gosta e tenha disponíveis.',
            xp: 30,
            image: doogieDoodle,
            imageAlt: 'Ilustração de uma pessoa',
        },
        {
            id: 'eat-fruit',
            category: 'nutrition',
            title: 'Coma uma fruta',
            description: 'Escolha uma fruta de sua preferência para incluir no seu dia.',
            xp: 15,
            image: doogieDoodle,
            imageAlt: 'Ilustração de uma pessoa',
        },
        {
            id: 'try-recipe',
            category: 'nutrition',
            title: 'Experimente uma receita saudável',
            description: 'Prepare ou experimente uma receita com alimentos variados.',
            xp: 30,
            image: doogieDoodle,
            imageAlt: 'Ilustração de uma pessoa',
        },
    ],
    hydration: [
        {
            id: 'water-500',
            category: 'hydration',
            title: 'Beba 500 ml de água',
            description: 'Distribua o consumo ao longo do dia. Isso equivale a 2 copos de 250 ml.',
            xp: 20,
            image: swingingDoodle,
            imageAlt: 'Ilustração de uma pessoa',
        },
        {
            id: 'water-750',
            category: 'hydration',
            title: 'Beba 750 ml de água',
            description: 'Tente consumir essa quantidade ao longo do dia: são 3 copos de 250 ml.',
            xp: 25,
            image: swingingDoodle,
            imageAlt: 'Ilustração de uma pessoa',
        },
        {
            id: 'water-1000',
            category: 'hydration',
            title: 'Beba 1.000 ml de água',
            description:
                'Distribua 1 litro de água ao longo do dia, equivalente a 4 copos de 250 ml.',
            xp: 30,
            image: swingingDoodle,
            imageAlt: 'Ilustração de uma pessoa',
        },
    ],
};

const CATEGORIES = Object.keys(MISSION_OPTIONS) as DailyMissionCategory[];

function getLocalDateKey() {
    const today = new Date();
    const year = today.getFullYear();
    const month = String(today.getMonth() + 1).padStart(2, '0');
    const day = String(today.getDate()).padStart(2, '0');

    return `${year}-${month}-${day}`;
}

function drawDailyMissions(): DailyMission[] {
    return CATEGORIES.map((category) => {
        const options = MISSION_OPTIONS[category];
        const randomIndex = Math.floor(Math.random() * options.length);

        return {
            ...options[randomIndex],
            status: 'pending',
        };
    });
}

export function getDailyMissions(): DailyMission[] {
    const storageKey = `dario-daily-missions-${getLocalDateKey()}`;

    try {
        const savedMissions = localStorage.getItem(storageKey);

        if (savedMissions) {
            const parsedMissions = JSON.parse(savedMissions) as DailyMission[];

            if (
                Array.isArray(parsedMissions) &&
                parsedMissions.length === 4 &&
                CATEGORIES.every((category) =>
                    parsedMissions.some((mission) => mission.category === category)
                )
            ) {
                return parsedMissions;
            }
        }
    } catch {
        localStorage.removeItem(storageKey);
    }

    const missions = drawDailyMissions();
    localStorage.setItem(storageKey, JSON.stringify(missions));

    return missions;
}

export function saveDailyMissions(missions: DailyMission[]) {
    const storageKey = `dario-daily-missions-${getLocalDateKey()}`;
    localStorage.setItem(storageKey, JSON.stringify(missions));
}
