import readingDoodle from '../../../assets/illustrations/light/ReadingSideDoodle.svg';
import coffeeDoddle from '../../../assets/illustrations/light/CoffeeDoddle.svg';
import iceCreamDoodle from '../../../assets/illustrations/light/IceCreamDoodle.svg';
import dancingDoodle from '../../../assets/illustrations/light/DancingDoodle.svg';

import type { MissionCategory } from '../../../types/missions.types';

export const CATEGORY_INFO: Record<
    MissionCategory,
    {
        label: string;
        color: string;
    }
> = {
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

export const CATEGORY_ILLUSTRATIONS: Record<
    MissionCategory,
    {
        image: string;
        imageAlt: string;
    }
> = {
    exercise: {
        image: dancingDoodle,
        imageAlt: 'Ilustração de uma pessoa se exercitando',
    },
    selfcare: {
        image: readingDoodle,
        imageAlt: 'Ilustração de uma pessoa lendo',
    },
    nutrition: {
        image: iceCreamDoodle,
        imageAlt: 'Ilustração de uma pessoa carregando um sorvete',
    },
    hydration: {
        image: coffeeDoddle,
        imageAlt: 'Ilustração de uma pessoa carregando uma xícara',
    },
};
