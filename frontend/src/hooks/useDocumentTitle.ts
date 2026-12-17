import { useEffect } from 'react';

export default function useDocumentTitle(title: string) {
    useEffect(() => {
        const previousTitle = document.title;

        document.title = title ? `${title} | DARIO` : 'DARIO';

        return () => {
            document.title = previousTitle;
        };
    }, [title]);
}
