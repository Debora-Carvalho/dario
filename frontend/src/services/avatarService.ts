const avatarModules = import.meta.glob('../assets/avatars/*.svg', {
    eager: true,
    import: 'default',
}) as Record<string, string>;

const avatarImages: Record<string, string> = Object.fromEntries(
    Object.entries(avatarModules).map(([path, imageUrl]) => {
        const fileName =
            path
                .split('/')
                .pop()
                ?.replace(/\.svg$/, '') ?? '';

        return [fileName, imageUrl];
    })
);

const avatarService = {
    buscarAvatar(avatarId: string | null | undefined): string | null {
        if (!avatarId) return null;

        return avatarImages[avatarId.trim()] ?? null;
    },
};

export default avatarService;
