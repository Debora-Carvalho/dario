export interface HelpQuestion {
    id: string;
    question: string;
    answer: string;
}

export interface HelpTopic {
    id: string;
    title: string;
    description: string;
    questions: HelpQuestion[];
}

export const helpTopics: HelpTopic[] = [
    {
        id: 'primeiros-passos',
        title: 'Primeiros passos',
        description: 'Conheça a plataforma e descubra como começar.',
        questions: [
            {
                id: 'o-que-e-dario',
                question: 'O que é o DARIO?',
                answer: 'O DARIO é uma plataforma voltada à promoção da saúde e do bem-estar. Por meio de missões, atividades e recursos interativos, você pode desenvolver hábitos saudáveis e acompanhar sua jornada de autocuidado.',
            },
            {
                id: 'como-comecar',
                question: 'Como posso começar a utilizar a plataforma?',
                answer: 'Após criar sua conta e acessar a plataforma, explore as missões disponíveis, conheça os recursos de autocuidado e escolha pequenas atividades para incluir na sua rotina.',
            },
            {
                id: 'como-funciona',
                question: 'Como funciona a gamificação?',
                answer: 'O DARIO utiliza elementos de gamificação, como experiência (XP), níveis, conquistas e desafios, para incentivar a participação nas atividades e tornar sua jornada mais interativa.',
            },
        ],
    },
    {
        id: 'conta-e-perfil',
        title: 'Conta e perfil',
        description: 'Saiba como gerenciar suas informações pessoais.',
        questions: [
            {
                id: 'editar-perfil',
                question: 'Como posso editar meu perfil?',
                answer: 'Acesse seu perfil e selecione a opção de edição. Nessa área, você poderá atualizar suas informações pessoais e escolher outro avatar para representar sua conta.',
            },
            {
                id: 'alterar-avatar',
                question: 'Como posso trocar meu avatar?',
                answer: 'Na página de edição do perfil, clique em "Alterar avatar", escolha uma das opções disponíveis e confirme sua seleção.',
            },
            {
                id: 'dados-cadastro',
                question: 'Quais informações posso cadastrar?',
                answer: 'O cadastro pode incluir informações como nome, e-mail, data de nascimento, localização e gênero. Os campos solicitados podem variar conforme a versão da plataforma.',
            },
        ],
    },
    {
        id: 'missoes-e-recompensas',
        title: 'Missões e recompensas',
        description: 'Entenda como funcionam as atividades e conquistas.',
        questions: [
            {
                id: 'o-que-sao-missoes',
                question: 'O que são as missões?',
                answer: 'As missões são atividades propostas pelo DARIO para incentivar hábitos saudáveis, práticas de autocuidado e pequenas mudanças positivas na rotina.',
            },
            {
                id: 'como-ganhar-xp',
                question: 'Como posso ganhar XP?',
                answer: 'Você pode acumular experiência ao realizar atividades e concluir missões que oferecem recompensas em XP. Consulte as informações de cada missão para conhecer sua recompensa.',
            },
            {
                id: 'o-que-sao-conquistas',
                question: 'O que são as conquistas?',
                answer: 'As conquistas representam marcos alcançados durante sua jornada no DARIO. Elas ajudam a acompanhar seu progresso e reconhecer sua dedicação.',
            },
            {
                id: 'dias-ativos',
                question: 'Como funciona o acompanhamento de dias ativos?',
                answer: 'Um dia é considerado ativo quando você realiza pelo menos uma atividade válida, como concluir uma missão, registrar atividade física, consumir água, finalizar uma meditação, registrar autocuidado ou atualizar seu progresso em um desafio. Apenas acessar a plataforma não conta como atividade.',
            },
        ],
    },
    {
        id: 'autocuidado-e-atividades',
        title: 'Autocuidado e atividades',
        description: 'Descubra os recursos disponíveis para cuidar de você.',
        questions: [
            {
                id: 'registrar-atividade',
                question: 'Como posso registrar uma atividade física?',
                answer: 'Acesse a área de atividades físicas e utilize a opção de registro para informar a atividade realizada e os dados solicitados.',
            },
            {
                id: 'consumo-agua',
                question: 'Como registrar meu consumo de água?',
                answer: 'Na área destinada ao acompanhamento da hidratação, você poderá registrar a quantidade de água consumida e acompanhar seu progresso.',
            },
            {
                id: 'meditacao',
                question: 'Como funcionam as sessões de meditação?',
                answer: 'O DARIO disponibiliza sessões guiadas de meditação com áudio para ajudar você a reservar alguns minutos da rotina para relaxar e praticar o autocuidado.',
            },
            {
                id: 'autocuidado',
                question: 'O que posso registrar como autocuidado?',
                answer: 'Você pode registrar pequenas ações realizadas para cuidar do seu bem-estar. O objetivo é reconhecer e acompanhar atitudes positivas na sua rotina.',
            },
        ],
    },
    {
        id: 'mapa-e-eventos',
        title: 'Mapa e eventos',
        description: 'Saiba como explorar locais e atividades próximas.',
        questions: [
            {
                id: 'mapa',
                question: 'Para que serve o mapa do DARIO?',
                answer: 'O mapa permite explorar espaços e serviços relacionados à saúde e ao bem-estar, facilitando a descoberta de locais que podem contribuir para uma rotina mais saudável.',
            },
            {
                id: 'localizacao',
                question: 'Preciso compartilhar minha localização?',
                answer: 'Alguns recursos do mapa podem solicitar acesso à localização para apresentar resultados próximos. Você pode controlar essa permissão nas configurações do seu dispositivo.',
            },
            {
                id: 'eventos',
                question: 'Como funcionam os eventos?',
                answer: 'A área de eventos reúne atividades relacionadas à saúde e ao bem-estar. Consulte as informações de cada evento para conhecer seus detalhes e formas de participação.',
            },
        ],
    },
    {
        id: 'privacidade-e-seguranca',
        title: 'Privacidade e segurança',
        description: 'Entenda como cuidar da sua conta e das suas informações.',
        questions: [
            {
                id: 'dados-pessoais',
                question: 'Como minhas informações são utilizadas?',
                answer: 'As informações fornecidas durante o uso da plataforma devem ser tratadas conforme as finalidades informadas na Política de Privacidade do DARIO e a legislação aplicável.',
            },
            {
                id: 'seguranca-conta',
                question: 'Como posso proteger minha conta?',
                answer: 'Utilize uma senha segura, não compartilhe suas credenciais e evite acessar sua conta em dispositivos públicos sem encerrar a sessão.',
            },
            {
                id: 'politica-privacidade',
                question: 'Onde posso consultar a Política de Privacidade?',
                answer: 'Você pode consultar a Política de Privacidade do DARIO para conhecer as informações sobre tratamento de dados pessoais, finalidades e direitos dos usuários.',
            },
        ],
    },
];
