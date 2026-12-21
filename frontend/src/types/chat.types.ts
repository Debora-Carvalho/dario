export type TipoConteudoEducativo = 'MITOS_E_VERDADES' | 'PREVENCAO';

export type TipoEtapaEducativa = 'MENSAGEM' | 'PERGUNTA' | 'FINALIZACAO';

export type StatusSessaoEducativa = 'EM_ANDAMENTO' | 'CONCLUIDA';

export interface ConteudoEducativo {
    id: number;
    titulo: string;
    descricao: string;
    categoria: string;
    tipo: TipoConteudoEducativo;
    fonte: string;
    urlFonte: string;
    disponivel: boolean;
    criadoEm: string;
}

export interface EtapaEducativa {
    id: number;
    conteudoId: number;
    tipo: TipoEtapaEducativa;
    texto: string;
    ordem: number;
    proximaEtapaId: number | null;
}

export interface OpcaoEtapa {
    id: number;
    texto: string;
}

export interface SessaoEducativa {
    id: number;
    conteudoId: number;
    tituloConteudo: string;
    etapaAtual: EtapaEducativa | null;
    opcoes: OpcaoEtapa[];
    status: StatusSessaoEducativa;
    xpConcedido: boolean;
    iniciadaEm: string;
    concluidaEm: string | null;
}

export interface RespostaEducativa {
    id: number;
    sessaoId: number;
    etapaId: number;
    opcaoId: number;
    opcaoSelecionada: string;
    correta: boolean;
    explicacao: string;
    proximaEtapaId: number | null;
    respondidaEm: string;
}

export interface MensagemChat {
    id: string;
    tipo: 'DARIO' | 'USUARIO' | 'FEEDBACK';
    texto: string;
    correta?: boolean;
}
