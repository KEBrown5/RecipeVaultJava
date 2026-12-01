import {
    createContext,
    useCallback,
    useContext,
    useEffect,
    useMemo,
    useState,
    type ReactNode,
} from "react";

import { useQueryClient } from "@tanstack/react-query";
import type { User, UserLoginRequest } from "../domain/domain";
import { getCurrentUser, login } from "../lib/api";

interface AuthContextType {
    isAuthenticated: boolean;
    user: User | null;
    loading: boolean;
    login: (request: UserLoginRequest) => Promise<void>;
    logoutUser: () => void;
    refreshUser: () => Promise<void>; // reloads the user after their account details change
}

const AuthContext = createContext<AuthContextType | undefined>(undefined);

interface AuthProviderProps {
    children: ReactNode;
}

export function AuthProvider({ children }: AuthProviderProps) {
    const [user, setUser] = useState<User | null>(null);
    const [loading, setLoading] = useState(true);
    const queryClient = useQueryClient();

    const isAuthenticated = user !== null;

    // UseCallback prevents loading of the user from running everytime 
    // the page has to re-render
    const loadCurrentUser = useCallback(async () => {
        const token = localStorage.getItem("token");

        // If a token does not exist, the user doesn't either
        if (!token) {
            setUser(null);
            setLoading(false);
            return;
        }

        // Fetch and set the current user
        // If the api call fails, the user will never be set
        try {
            const response = await getCurrentUser();

            setUser(response);
        } catch (error) {
            console.error(error);
            localStorage.removeItem("token");
            setUser(null);
        } finally {
            setLoading(false);
        }
    }, []); // setters are stable; getCurrentUser is a module import

    const loginUser = useCallback(
        async (request: UserLoginRequest) => {
            const responseBody = await login(request);
            localStorage.setItem("token", responseBody.token);
            // Cached query keys don't include the user, so drop anything fetched as someone else
            queryClient.resetQueries();
            await loadCurrentUser();
        },
        [loadCurrentUser, queryClient],
    );

    const logoutUser = useCallback(() => {
        localStorage.removeItem("token");
        setUser(null);
        // Clears cached data (e.g. private recipes and drafts) so the next user can't see it.
        // resetQueries also refetches anything still on screen, now without the token
        queryClient.resetQueries();
    }, [queryClient]);

    useEffect(() => {
        loadCurrentUser();
    }, [loadCurrentUser]);

    // useMemo caches the result of a function between re-renders
    const value = useMemo<AuthContextType>(
        () => ({
            isAuthenticated,
            user,
            loading,
            login: loginUser,
            logoutUser,
            refreshUser: loadCurrentUser,
        }),
        [isAuthenticated, user, loading, loginUser, logoutUser, loadCurrentUser],
    );

    return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>;
}

export function useAuth() {
    const context = useContext(AuthContext);

    if (!context) {
        throw new Error("useAuth must be used inside AuthProvider");
    }

    return context;
}