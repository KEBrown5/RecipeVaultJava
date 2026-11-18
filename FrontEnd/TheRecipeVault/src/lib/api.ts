import type { CreateRecipeRequest, CreateUserRequest, UserLoginRequest } from "@/domain/domain";
import { apiFetch } from "./apiFetch";

const baseRecipeUrl = "http://localhost:8080/api/v1/recipes";
const baseUserUrl = "http://localhost:8080/api/v1/users";
const baseAuthUrl = "http://localhost:8080/api/v1/auth";
const baseIngredientUrl = "http://localhost:8080/api/v1/ingredients";

// Public endpoint
// Sends user credentials to authenticate and login
export const login = async (request: UserLoginRequest) => {
    const response = await apiFetch(baseAuthUrl + "/login", {
        method: "POST",
        body: JSON.stringify(request),
        auth: false,
    });

    return response;
}

// Public endpoint
// Sends user credentials to create a new user account
export const createUser = async (request: CreateUserRequest) => {
    const response = await apiFetch(baseUserUrl + "/createUser", {
        method: "POST",
        body: JSON.stringify(request),
        auth: false,
    });

    return response;
}

// export const login = async (request: UserLoginRequest) => {
//     const response = await fetch(baseAuthUrl + "/login", {
//         method: "POST",
//         headers: {
//             "Content-Type": "application/json",
//         },
//         body: JSON.stringify(request),
//     });

//     if (!response.ok) {
//         throw new Error("Invalid username or password");
//     }

//     const responseBody = await response.json();

//     return responseBody;
// }

// Private endpoint
export const getCurrentUser = async () => {
    const response = await apiFetch(baseAuthUrl + "/getCurrentUser");

    // if (!response.ok) {
    //     throw new Error("User not found");
    // }

    // const responseBody = await response.json();

    return response;
}

// The baseRecipeUrl should be the endpoint that returns all recipes for the current user
export const getRecipes = async () => {
    const response = await apiFetch(baseRecipeUrl)

    // if (!response.ok) {
    //     throw new Error("Error fetching recipes");
    // }

    // const responseBody = await response.json();

    return response;
}

export const getRecipe = async (id: string) => {
    const response = await apiFetch(baseRecipeUrl + `/${id}`)

    return response;
}

export const createRecipe = async (request: CreateRecipeRequest) => {

}

export const updateRecipe = async () => {

}

export const deleteRecipe = async () => {

}

export const getIngredients = async (query: string) => {
    const response = await apiFetch(baseIngredientUrl + `?search=${encodeURIComponent(query)}`, {
        method: "GET",
        auth: false,
    });

    return response;
}