export interface JwtPayload {
    sub: string;       // email
    firstName?: string;
    lastName?: string;
    role: string;
    userId: number;
    exp: number;
}

export const getToken = (): string | null => {
    return localStorage.getItem('jwt');
};

export const setToken = (token: string): void => {
    localStorage.setItem('jwt', token);
};

export const removeToken = (): void => {
    localStorage.removeItem('jwt');
};

export const getPayload = (): JwtPayload | null => {
    const token = getToken();
    if (!token) return null;
    try {
        const parts = token.split('.');
        if (parts.length !== 3) return null;
        return JSON.parse(atob(parts[1])) as JwtPayload;
    } catch {
        return null;
    }
};

export const isAuthenticated = (): boolean => {
    const payload = getPayload();
    if (!payload || !payload.exp) return false;
    return Date.now() < payload.exp * 1000;
};

export const isAdmin = (): boolean => {
    const payload = getPayload();
    return payload?.role === 'ADMIN';
};

export const getDisplayName = (): string | null => {
    const payload = getPayload();
    if (!payload) return null;

    const fullName = [payload.firstName, payload.lastName]
        .filter(Boolean)
        .join(' ')
        .trim();

    return fullName || payload.sub || null;
};

export const logout = (navigate: (path: string) => void): void => {
    removeToken();
    navigate('/login');
};
