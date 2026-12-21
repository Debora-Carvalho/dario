import { useCallback, useEffect, useRef, useState } from 'react';

import useToast from '../hooks/useToast';

import educationalChatService from '../services/educationalChatService';

import type {
    ConteudoEducativo,
    MensagemChat,
    RespostaEducativa,
    SessaoEducativa,
    TipoConteudoEducativo,
} from '../types/chat.types';

export default function useEducationalChat() {
    const { success, error: showError } = useToast();

    const [conteudos, setConteudos] = useState<ConteudoEducativo[]>([]);
    const [tipoSelecionado, setTipoSelecionado] = useState<TipoConteudoEducativo | null>(null);
    const [conteudoSelecionado, setConteudoSelecionado] = useState<ConteudoEducativo | null>(null);

    const [sessao, setSessao] = useState<SessaoEducativa | null>(null);
    const [proximaSessao, setProximaSessao] = useState<SessaoEducativa | null>(null);

    const [mensagens, setMensagens] = useState<MensagemChat[]>([]);
    const [respostaAtual, setRespostaAtual] = useState<RespostaEducativa | null>(null);

    const [loading, setLoading] = useState(true);
    const [iniciando, setIniciando] = useState(false);
    const [processando, setProcessando] = useState(false);
    const [erro, setErro] = useState(false);

    const mensagemId = useRef(0);
    const operacaoEmAndamento = useRef(false);

    const criarMensagem = useCallback(
        (tipo: MensagemChat['tipo'], texto: string, correta?: boolean) => {
            mensagemId.current += 1;

            return {
                id: String(mensagemId.current),
                tipo,
                texto,
                correta,
            } satisfies MensagemChat;
        },
        []
    );

    const adicionarMensagem = useCallback(
        (tipo: MensagemChat['tipo'], texto: string, correta?: boolean) => {
            setMensagens((atuais) => [...atuais, criarMensagem(tipo, texto, correta)]);
        },
        [criarMensagem]
    );

    const carregarConteudos = useCallback(async () => {
        try {
            setLoading(true);
            setErro(false);

            const dados = await educationalChatService.listarConteudos();

            setConteudos(dados);
        } catch {
            setErro(true);
            showError('Não foi possível carregar os conteúdos educativos.');
        } finally {
            setLoading(false);
        }
    }, [showError]);

    useEffect(() => {
        let ativo = true;

        const carregar = async () => {
            try {
                const dados = await educationalChatService.listarConteudos();

                if (ativo) {
                    setConteudos(dados);
                    setErro(false);
                }
            } catch {
                if (ativo) {
                    setErro(true);
                    showError('Não foi possível carregar os conteúdos educativos.');
                }
            } finally {
                if (ativo) {
                    setLoading(false);
                }
            }
        };

        void carregar();

        return () => {
            ativo = false;
        };
    }, [showError]);

    const iniciarSessao = useCallback(
        async (conteudo: ConteudoEducativo) => {
            if (operacaoEmAndamento.current) return;

            try {
                operacaoEmAndamento.current = true;
                setIniciando(true);
                setConteudoSelecionado(conteudo);
                setMensagens([]);
                setRespostaAtual(null);
                setProximaSessao(null);

                const novaSessao = await educationalChatService.iniciarSessao(conteudo.id);

                setSessao(novaSessao);

                if (novaSessao.etapaAtual?.texto) {
                    adicionarMensagem('DARIO', novaSessao.etapaAtual.texto);
                }

                if (novaSessao.status === 'CONCLUIDA') {
                    success('Sessão concluída! Você recebeu 25 XP.');
                }
            } catch {
                setConteudoSelecionado(null);
                showError('Não foi possível iniciar essa sessão educativa.');
            } finally {
                setIniciando(false);
                operacaoEmAndamento.current = false;
            }
        },
        [adicionarMensagem, showError, success]
    );

    const responder = useCallback(
        async (opcaoId: number) => {
            if (
                !sessao ||
                !sessao.etapaAtual ||
                sessao.status !== 'EM_ANDAMENTO' ||
                operacaoEmAndamento.current
            ) {
                return;
            }

            try {
                operacaoEmAndamento.current = true;
                setProcessando(true);

                const opcaoSelecionada = sessao.opcoes.find((opcao) => opcao.id === opcaoId);

                if (!opcaoSelecionada) {
                    throw new Error('Alternativa não encontrada.');
                }

                adicionarMensagem('USUARIO', opcaoSelecionada.texto);

                const resposta = await educationalChatService.registrarResposta(
                    sessao.id,
                    sessao.etapaAtual.id,
                    opcaoId
                );

                setRespostaAtual(resposta);

                adicionarMensagem('FEEDBACK', resposta.explicacao, resposta.correta);

                const sessaoAtualizada = await educationalChatService.buscarSessao(sessao.id);

                setProximaSessao(sessaoAtualizada);
            } catch {
                showError('Não foi possível registrar sua resposta.');
            } finally {
                setProcessando(false);
                operacaoEmAndamento.current = false;
            }
        },
        [sessao, adicionarMensagem, showError]
    );

    const avancar = useCallback(async () => {
        if (!sessao || operacaoEmAndamento.current) return;

        try {
            operacaoEmAndamento.current = true;
            setProcessando(true);

            const atualizada = await educationalChatService.avancarMensagem(sessao.id);

            setSessao(atualizada);

            if (atualizada.etapaAtual?.texto) {
                adicionarMensagem('DARIO', atualizada.etapaAtual.texto);
            }

            if (atualizada.status === 'CONCLUIDA') {
                success('Sessão concluída! Você recebeu 25 XP.');
            }
        } catch {
            showError('Não foi possível avançar na sessão.');
        } finally {
            setProcessando(false);
            operacaoEmAndamento.current = false;
        }
    }, [sessao, adicionarMensagem, showError, success]);

    const continuar = useCallback(() => {
        if (!proximaSessao) return;

        setSessao(proximaSessao);
        setProximaSessao(null);
        setRespostaAtual(null);

        if (proximaSessao.etapaAtual?.texto) {
            adicionarMensagem('DARIO', proximaSessao.etapaAtual.texto);
        }

        if (proximaSessao.status === 'CONCLUIDA') {
            success('Sessão concluída! Você recebeu 25 XP.');
        }
    }, [proximaSessao, adicionarMensagem, success]);

    const voltarParaConteudos = useCallback(() => {
        setSessao(null);
        setProximaSessao(null);
        setConteudoSelecionado(null);
        setRespostaAtual(null);
        setMensagens([]);
        setTipoSelecionado(null);
    }, []);

    const conteudosFiltrados = conteudos.filter((conteudo) => conteudo.tipo === tipoSelecionado);

    const concluida = sessao?.status === 'CONCLUIDA';

    const aguardandoContinuacao = proximaSessao !== null;

    const etapaAtual = sessao?.etapaAtual ?? null;

    const podeResponder =
        etapaAtual?.tipo === 'PERGUNTA' &&
        sessao?.status === 'EM_ANDAMENTO' &&
        !respostaAtual &&
        !aguardandoContinuacao;

    const podeAvancar = etapaAtual?.tipo === 'MENSAGEM' && sessao?.status === 'EM_ANDAMENTO';

    const podeContinuar = aguardandoContinuacao;

    return {
        conteudos,
        conteudosFiltrados,
        tipoSelecionado,
        setTipoSelecionado,
        conteudoSelecionado,
        sessao,
        proximaSessao,
        mensagens,
        respostaAtual,
        loading,
        iniciando,
        processando,
        erro,
        concluida,
        podeResponder,
        podeAvancar,
        podeContinuar,
        carregarConteudos,
        iniciarSessao,
        responder,
        avancar,
        continuar,
        voltarParaConteudos,
    };
}
