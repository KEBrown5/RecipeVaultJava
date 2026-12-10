import type { CreateRecipeRequest, CreateRecipeResponse, CreateTagRequest, CreateUserRequest, GetRecipeDetailsResponse, Recipe, RecipeFilters, RecipeScope, SpringBootPagination, Tag, UpdatePasswordRequest, UpdateRecipeRequest, UpdateRecipeResponse, UpdateUserRequest, UserLoginRequest } from "@/domain/domain";
import { apiFetch } from "./apiFetch";

const baseRecipeUrl = "http://localhost:8080/api/v1/recipes";
const basePublicUrl = "http://localhost:8080/api/v1/public/recipes";
const baseUserUrl = "http://localhost:8080/api/v1/users";
const baseAuthUrl = "http://localhost:8080/api/v1/auth";
const baseIngredientUrl = "http://localhost:8080/api/v1/ingredients";
const baseTagUrl = "http://localhost:8080/api/v1/tags"
const baseImageUrl = "http://localhost:8080/api/v1/images"

// Public endpoint
// Sends user credentials to authenticate and login
export const login = async (request: UserLoginRequest) => {
    const response = await apiFetch(baseAuthUrl + "/login", {
        method: "POST",
        body: JSON.stringify(request),
    });

    return response;
}

// Public endpoint
// Sends user credentials to create a new user account
export const createUser = async (request: CreateUserRequest) => {
    const response = await apiFetch(baseUserUrl + "/createUser", {
        method: "POST",
        body: JSON.stringify(request),
    });

    return response;
}

// Private endpoint
export const getCurrentUser = async () => {
    const response = await apiFetch(baseAuthUrl + "/getCurrentUser");

    return response;
}

// Private endpoint
// Updates the current user's username and email
export const updateUser = async (request: UpdateUserRequest) => {
    const response = await apiFetch(baseUserUrl + "/updateUser", {
        method: "PUT",
        body: JSON.stringify(request),
    });

    return response;
}

// Private endpoint
// Sets a new password for the current user
export const updatePassword = async (request: UpdatePasswordRequest) => {
    const response = await apiFetch(baseUserUrl + "/updatePassword", {
        method: "PUT",
        body: JSON.stringify(request),
    });

    return response;
}

// Private endpoint
// Permanently deletes the current user's account along with their recipes and images
export const deleteAccount = async (): Promise<void> => {
    await apiFetch(baseUserUrl, {
        method: "DELETE",
    });
}

// The one place each scope's endpoint and auth requirement is defined.
// base: used for both the list and fetching by id
// listPath: appended to base for the list endpoint
const recipeEndpoints: Record<RecipeScope, { base: string; listPath: string; }> = {
    public:  { base: basePublicUrl, listPath: "" },
    private: { base: baseRecipeUrl, listPath: "" },
    drafts:  { base: baseRecipeUrl, listPath: "/drafts" },
};

export const getRecipes = async ({scope, page = 0, size = 10, tagId, sort, search}: RecipeFilters): Promise<SpringBootPagination<Recipe>> => {
    const params = new URLSearchParams({page: String(page), size: String(size)});

    // Tags belong to one user, so only their own lists can be filtered by one
    if (tagId && scope !== "public") {
        params.set("tagId", tagId);
    }

    if (sort) {
        params.set("sort", sort);
    }

    if (search) {
        params.set("search", search);
    }

    const { base, listPath } = recipeEndpoints[scope];
    return await apiFetch(`${base}${listPath}?${params}`);
}

// Theoretically, I shouldn't need draft as a scope as drafts are hardcoded private
// Therefore, it should be between public and private recipe. 

// Possible:
// Have one endpoint for fetching a recipe by id
// If the recipe publicity is private, check if the provided auth token matches the userId
// If no token was sent or it doesn't match, return a 404?
// - This would allow requests through the filter regardless of who is making it,
// - which in theory shouldn't be an issue as ownership is checked at service level as well,
// - but may not be best practice

// Alternatively, maintain 2 getRecipe endpoints, one for private recipes that are protected in the filter
// and one for public recipes, which allow all requests through to view

export const getRecipe = async (id: string, scope: RecipeScope): Promise<Recipe> => {
    const { base } = recipeEndpoints[scope];
    return await apiFetch(`${base}/${id}`);
}

// Builds the multipart body that create and update both expect:
// a "recipe" part containing the JSON, and an optional "image" part containing the file
const toRecipeFormData = (recipe: CreateRecipeRequest, image?: File) => {
    const formData = new FormData();
    formData.append("recipe", new Blob([JSON.stringify(recipe)], { type: "application/json" }));

    if (image) {
        formData.append("image", image);
    }

    return formData;
}

// Don't set Content-Type on these - the browser sets multipart/form-data with the right boundary
export const createRecipe = async ({ recipe, image }: { recipe: CreateRecipeRequest; image?: File }): Promise<CreateRecipeResponse> => {
    const response = await apiFetch(baseRecipeUrl, {
        method: "POST",
        body: toRecipeFormData(recipe, image),
    });

    return response;
}

// Without an image the recipe keeps its current one; with one, the backend replaces it
export const updateRecipe = async ({ id, recipe, image }: { id: string; recipe: UpdateRecipeRequest; image?: File }): Promise<UpdateRecipeResponse> => {
    const response = await apiFetch(baseRecipeUrl + `/${id}`, {
        method: "PUT",
        body: toRecipeFormData(recipe, image),
    });

    return response;
}

export const deleteRecipe = async (id: string): Promise<void> => {
    await apiFetch(baseRecipeUrl + `/${id}`, {
        method: "DELETE",
    });
}

export const getIngredients = async (query: string) => {
    const response = await apiFetch(baseIngredientUrl + `?search=${encodeURIComponent(query)}`, {
        method: "GET",
    });

    return response;
}

export const createTag = async (request: CreateTagRequest): Promise<Tag> => {
    const response = await apiFetch(baseTagUrl, {
        method: "POST",
        body: JSON.stringify(request),
    });

    return response;
}

// Asks for a large page so the tag picker sees all of the user's tags, not just Spring's default 20
export const getTags = async (): Promise<SpringBootPagination<Tag>> => {
    const response = await apiFetch(baseTagUrl + "?size=1000");

    return response;
}

// Optional auth: the owner's token unlocks their private/draft recipe images,
// while logged-out visitors can still load images of published public recipes
export const getImage = async (path: string): Promise<Blob> => {
    const response = await apiFetch(`http://localhost:8080${path}`, {
        method: "GET",
        responseType: "blob",
    });

    return response;
}