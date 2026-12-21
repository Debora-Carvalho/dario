import api from '../config/api';
import type { ApiCampaign, HealthCampaign } from '../types/events.types';

function mapCampaign(campaign: ApiCampaign, inicio: string, fim: string): HealthCampaign | null {
    if (!campaign.ativa) {
        return null;
    }

    if (!campaign.recorrente) {
        if (!campaign.dataInicio || !campaign.dataFim) {
            return null;
        }

        return {
            id: campaign.id,
            title: campaign.titulo,
            description: campaign.descricao,
            startDate: campaign.dataInicio,
            endDate: campaign.dataFim,
            category: campaign.categoria,
            ribbonColor: campaign.corFaixa,
        };
    }

    if (
        campaign.mesInicio == null ||
        campaign.diaInicio == null ||
        campaign.mesFim == null ||
        campaign.diaFim == null
    ) {
        return null;
    }

    const inicioPeriodo = new Date(`${inicio}T00:00:00`);
    const fimPeriodo = new Date(`${fim}T00:00:00`);

    for (let ano = inicioPeriodo.getFullYear() - 1; ano <= fimPeriodo.getFullYear(); ano++) {
        const dataInicio = new Date(ano, campaign.mesInicio - 1, campaign.diaInicio);

        const atravessaAno =
            campaign.mesFim < campaign.mesInicio ||
            (campaign.mesFim === campaign.mesInicio && campaign.diaFim < campaign.diaInicio);

        const dataFim = new Date(
            ano + (atravessaAno ? 1 : 0),
            campaign.mesFim - 1,
            campaign.diaFim
        );

        const inicioFormatado = [
            dataInicio.getFullYear(),
            String(dataInicio.getMonth() + 1).padStart(2, '0'),
            String(dataInicio.getDate()).padStart(2, '0'),
        ].join('-');

        const fimFormatado = [
            dataFim.getFullYear(),
            String(dataFim.getMonth() + 1).padStart(2, '0'),
            String(dataFim.getDate()).padStart(2, '0'),
        ].join('-');

        if (inicioFormatado <= fim && fimFormatado >= inicio) {
            return {
                id: campaign.id,
                title: campaign.titulo,
                description: campaign.descricao,
                startDate: inicioFormatado,
                endDate: fimFormatado,
                category: campaign.categoria,
                ribbonColor: campaign.corFaixa,
            };
        }
    }

    return null;
}

const campaignService = {
    async listarPorPeriodo(inicio: string, fim: string): Promise<HealthCampaign[]> {
        const response = await api.get<ApiCampaign[]>('/api/campanhas/periodo', {
            params: { inicio, fim },
        });

        return response.data
            .map((campaign) => mapCampaign(campaign, inicio, fim))
            .filter((campaign): campaign is HealthCampaign => campaign !== null);
    },
};

export default campaignService;
