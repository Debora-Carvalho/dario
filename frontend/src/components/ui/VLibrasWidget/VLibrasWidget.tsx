import { useEffect } from 'react';

declare global {
    interface Window {
        VLibras?: {
            Widget: new (url: string) => unknown;
        };
        darioVLibrasInitialized?: boolean;
    }
}

let initialization: Promise<void> | null = null;

function createWidgetContainer() {
    const container = document.createElement('div');
    container.className = 'enabled';
    container.setAttribute('vw', '');

    const accessButton = document.createElement('div');
    accessButton.className = 'active';
    accessButton.setAttribute('vw-access-button', '');

    const pluginWrapper = document.createElement('div');
    pluginWrapper.setAttribute('vw-plugin-wrapper', '');

    const pluginTopWrapper = document.createElement('div');
    pluginTopWrapper.className = 'vw-plugin-top-wrapper';
    pluginWrapper.appendChild(pluginTopWrapper);

    container.append(accessButton, pluginWrapper);
    document.body.appendChild(container);

    return container;
}

function initializeVLibrasWidget() {
    if (window.darioVLibrasInitialized || initialization) {
        return;
    }

    initialization = new Promise<void>((resolve, reject) => {
        const container = createWidgetContainer();
        const script = document.createElement('script');

        script.src = 'https://vlibras.gov.br/app/vlibras-plugin.js';
        script.async = true;
        script.onload = () => resolve();
        script.onerror = () => {
            container.remove();
            reject(new Error('Não foi possível carregar o widget do VLibras.'));
        };

        document.head.appendChild(script);
    })
        .then(() => {
            if (!window.VLibras) {
                throw new Error('O script do VLibras foi carregado sem disponibilizar o widget.');
            }

            new window.VLibras.Widget('https://vlibras.gov.br/app');
            window.darioVLibrasInitialized = true;
        })
        .catch((error: unknown) => {
            console.error('Falha ao inicializar o widget do VLibras.', error);
        });
}

export default function VLibrasWidget() {
    useEffect(() => {
        initializeVLibrasWidget();
    }, []);

    return null;
}
