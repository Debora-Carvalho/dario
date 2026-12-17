import momentOfPeace from '../../../assets/audio/meditation/moment-of-peace.mp3';
import peacefulGarden from '../../../assets/audio/meditation/peaceful-garden.mp3';
import calmness from '../../../assets/audio/meditation/calmness.mp3';
import softMeditation from '../../../assets/audio/meditation/soft-meditation.mp3';
import serenity from '../../../assets/audio/meditation/serenity.mp3';
import circlesOfTranquility from '../../../assets/audio/meditation/circles-of-tranquility.mp3';

export interface MeditationTrack {
    id: string;
    title: string;
    artist: string;
    duration: string;
    durationInSeconds: number;
    src: string;
}

export const meditationTracks: MeditationTrack[] = [
    {
        id: 'moment-of-peace',
        title: 'Momento de paz',
        artist: 'AtlasAudio',
        duration: '2:30',
        durationInSeconds: 150,
        src: momentOfPeace,
    },
    {
        id: 'peaceful-garden',
        title: 'Jardim tranquilo',
        artist: 'HarumachiMusic',
        duration: '2:59',
        durationInSeconds: 179,
        src: peacefulGarden,
    },
    {
        id: 'calmness',
        title: 'Calmaria',
        artist: 'AtlasAudio',
        duration: '2:24',
        durationInSeconds: 144,
        src: calmness,
    },
    {
        id: 'soft-meditation',
        title: 'Meditação suave',
        artist: 'AtlasAudio',
        duration: '2:04',
        durationInSeconds: 124,
        src: softMeditation,
    },
    {
        id: 'serenity',
        title: 'Serenidade',
        artist: 'DanyVin',
        duration: '4:19',
        durationInSeconds: 259,
        src: serenity,
    },
    {
        id: 'circles-of-tranquility',
        title: 'Círculos de tranquilidade',
        artist: 'Fugu Vibes',
        duration: '2:55',
        durationInSeconds: 175,
        src: circlesOfTranquility,
    },
];
