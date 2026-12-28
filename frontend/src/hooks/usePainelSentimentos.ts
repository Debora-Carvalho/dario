import { useCallback, useEffect, useState } from 'react';

import useAuth from './useAuth';
import sentimentoService from '../services/sentimentoService';
import type { PainelSentimentos } from '../types/sentimento.types';

const sentimentoCache = new Map<string, { painel: PainelSentimentos; updatedAt: number }>();
const CACHE_TTL_MS = 5 * 60 * 1000;

export function invalidatePainelSentimentosCache(usuarioId?: string) {
    if (usuarioId) {
        sentimentoCache.delete(usuarioId);
        return;
    }

    sentimentoCache.clear();
}

export default function usePainelSentimentos() {
    const { usuario, loading: authLoading } = useAuth();
    const usuarioId = usuario?.id;

    const [loadedPainel, setLoadedPainel] = useState<{
        usuarioId: string;
        painel: PainelSentimentos;
    } | null>(null);
    const [requestError, setRequestError] = useState<string | null>(null);
    const [requestLoading, setRequestLoading] = useState(true);
    const [reloadKey, setReloadKey] = useState(0);

    const recarregar = useCallback(() => {
        setRequestLoading(true);
        setReloadKey((current) => current + 1);
    }, []);

    useEffect(() => {
        if (authLoading || !usuarioId) {
            return;
        }

        const currentUserId = usuarioId;
        let active = true;
        const cached = sentimentoCache.get(currentUserId);
        const cacheStillValid = cached && Date.now() - cached.updatedAt < CACHE_TTL_MS;

        if (cacheStillValid) {
            return () => {
                active = false;
            };
        }

        sentimentoService
            .buscarPainelMensal(currentUserId)
            .then((painel) => {
                if (active) {
                    sentimentoCache.set(currentUserId, {
                        painel,
                        updatedAt: Date.now(),
                    });
                    setLoadedPainel({ usuarioId: currentUserId, painel });
                    setRequestError(null);
                }
            })
            .catch(() => {
                if (active) {
                    setRequestError('Não foi possível carregar seus sentimentos.');
                }
            })
            .finally(() => {
                if (active) {
                    setRequestLoading(false);
                }
            });

        return () => {
            active = false;
        };
    }, [usuarioId, authLoading, reloadKey]);

    const cachedPainel = usuarioId ? sentimentoCache.get(usuarioId)?.painel : undefined;
    const painel =
        usuarioId && cachedPainel
            ? cachedPainel
            : usuarioId && loadedPainel?.usuarioId === usuarioId
              ? loadedPainel.painel
              : null;

    const loading =
        authLoading ||
        (!!usuarioId && !cachedPainel && (requestLoading || (!painel && !requestError)));

    return { painel, loading, error: requestError, recarregar };
}
