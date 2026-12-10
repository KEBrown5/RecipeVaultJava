// TODO - This needs to only check for token validation on protected endpoints

import type { FieldValues, Path, UseFormSetError } from "react-hook-form";

// true (default): token required, throws if missing
// "optional": sends the token if there is one, otherwise calls the endpoint logged out
// false: never sends a token
export type AuthMode = boolean | "optional";

interface ApiFetchOptions extends RequestInit {
    auth?: AuthMode;
    responseType?: "json" | "blob"; // Defaults to json
}

// Helper function for creating API requests
// If an endpoint expects auth (Jwt) then the auth flag should be set to true (default)
// If an endpoint should be public (such as login) set the auth flag to false
export const apiFetch = async <T = unknown> (
    url: string,
    {auth = true, responseType = "json", ...options}: ApiFetchOptions = {},
) => {
    const headers = new Headers(options.headers);

    if (typeof options.body === "string" && !headers.has("Content-Type")) {
        headers.set("Content-Type", "application/json");
    }

    // If expecting auth, look for the user's JWT
    if (auth) {
        const token = localStorage.getItem("token");

        if (token) {
            headers.set("Authorization", `Bearer ${token}`);
        } else if (auth !== "optional") {
            throw new Error("User not authenticated");
        }
    }

    const response = await fetch(url, {...options, headers});

    if (!response.ok) {
        let body: ErrorResponse | null = null;
        try {
            body = await response.json();
        } catch {
            // error response wasn't JSON (proxy error page, empty body, etc.) 
        }
        console.log("Fetch Error at url: " + url);
        throw new ApiError(response.status, body);
    }

    if (response.status === 204) return undefined as T; // no body to parse

    // If the response type is expecting binary, return blobl
    // Otherwise default to JSON
    return responseType === "blob" ? response.blob() : response.json();
};

// Helper functions to create error objects that can return the exceptions
// thrown by springboot to the user (such as "email already registered")
export interface ErrorResponse {
    message: string,
    fieldErrors?: Record<string, string>,
};

export class ApiError extends Error {
    status: number;
    body: ErrorResponse | null;

    constructor(status: number, body: ErrorResponse | null) {
        super(body?.message ?? `Request failed with status ${status}`);
        this.status = status;
        this.body = body;
    }
}

export function applyApiError<T extends FieldValues>(
    err: unknown,
    setError: UseFormSetError<T>,
) {
    if (err instanceof ApiError) {
        const fields = err.body?.fieldErrors;
        if (fields && Object.keys(fields).length > 0) {
            Object.entries(fields).forEach(([field, message]) =>
                setError(field as Path<T>, { type: "server", message }),
            );
        } else {
            setError("root", { message: err.message });
        }
        return;
    }
    // fetch itself rejected: server down, network failure, or the "not authenticated" Error
    setError("root", { message: "Couldn't reach the server. Please try again." });
}