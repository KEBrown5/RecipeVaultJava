import type { CreateRecipeRequest, CreateRecipeResponse, CreateTagRequest, CreateUserRequest, UserLoginRequest } from "@/domain/domain";
import { apiFetch } from "./apiFetch";

const baseRecipeUrl = "http://localhost:8080/api/v1/recipes";
const baseUserUrl = "http://localhost:8080/api/v1/users";
const baseAuthUrl = "http://localhost:8080/api/v1/auth";
const baseIngredientUrl = "http://localhost:8080/api/v1/ingredients";
const baseTagUrl = "http://localhost:8080/api/v1/tags"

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

// Sends the recipe and its optional image in one multipart request:
// a "recipe" part containing the JSON, and an "image" part containing the file
export const createRecipe = async ({ recipe, image }: { recipe: CreateRecipeRequest; image?: File }): Promise<CreateRecipeResponse> => {
    const formData = new FormData();
    formData.append("recipe", new Blob([JSON.stringify(recipe)], { type: "application/json" }));

    if (image) {
        formData.append("image", image);
    }

    // Don't set Content-Type here - the browser sets multipart/form-data with the right boundary
    const response = await apiFetch(baseRecipeUrl, {
        method: "POST",
        body: formData,
    });

    return response;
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

export const createTag = async (request: CreateTagRequest) => {
    const response = await apiFetch(baseTagUrl, {
        method: "POST",
        body: JSON.stringify(request),
    });

    return response;
}

export const getTags = async () => {
    const response = await apiFetch(baseTagUrl);

    return response;
}