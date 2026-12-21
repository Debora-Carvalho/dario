export type ExerciseCategory = 'Alongamento' | 'Fortalecimento' | 'Cardio' | 'Mobilidade';

export type ExerciseDifficulty = 'Iniciante' | 'Intermediário' | 'Avançado';

export type ExerciseVisibility = 'PUBLIC' | 'PRIVATE';

export type BodyRegion =
    'Pernas' | 'Glúteos' | 'Abdômen' | 'Braços' | 'Peito' | 'Costas' | 'Ombros' | 'Corpo inteiro';

export interface Exercise {
    id: string;
    title: string;
    description: string;
    category: ExerciseCategory;
    duration: number;
    difficulty: ExerciseDifficulty;
    materials: string[];
    bodyRegions: BodyRegion[];
    videoUrl: string;
    visibility: ExerciseVisibility;
    createdBy: string | null;
    createdAt: string;
}

export interface ExerciseInput {
    title: string;
    description: string;
    category: ExerciseCategory;
    duration: number;
    difficulty: ExerciseDifficulty;
    materials: string[];
    bodyRegions: BodyRegion[];
    videoUrl: string;
    visibility: ExerciseVisibility;
}
