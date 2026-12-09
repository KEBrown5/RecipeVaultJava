import type { CreateRecipeRequest, CreateRecipeResponse, CreateTagRequest, CreateUserRequest, GetRecipeDetailsResponse, Recipe, RecipeFilters, RecipeScope, SpringBootPagination, Tag, UpdatePasswordRequest, UpdateRecipeRequest, UpdateRecipeResponse, UpdateUserRequest, UserLoginRequest } from "@/domain/domain";
import { apiFetch } from "./apiFetch";

const baseRecipeUrl = "http://localhost:8080/api/v1/recipes";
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

// Mapping between designated scope and the backend endpoints
const scopePath: Record<RecipeScope, string> = {
    private: "",
    drafts: "/drafts",
    public: "/public",
};

export const getRecipes = async ({scope, page = 0, size = 10, tagId, sort, query}: RecipeFilters): Promise<SpringBootPagination<Recipe>> => {
    const params = new URLSearchParams({page: String(page), size: String(size)});

    // Tags belong to one user, so only their own lists can be filtered by one
    if (tagId && scope !== "public") {
        params.set("tagId", tagId);
    }

    if (sort) {
        params.set("sort", sort);
    }

    if (query) {
        params.set("query", query);
    }

    // The public list is open to logged-out visitors, but sends the token when there is one
    // so the backend can leave out the user's own recipes; the user's own lists need a token
    const response = await apiFetch(`${baseRecipeUrl}${scopePath[scope]}?${params}`, {
        auth: scope === "public" ? "optional" : true,
    });

    return response;
}

// Optional auth: logged-in users can see their own private recipes,
// while logged-out visitors can still open published public ones
export const getRecipe = async (id: string): Promise<Recipe> => {
    const response = await apiFetch(baseRecipeUrl + `/${id}`, { auth: "optional" })

    return response;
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
    const response = await apiFetch(baseRecipeUrl + `/update/${id}`, {
        method: "PUT",
        body: toRecipeFormData(recipe, image),
    });

    return response;
}

export const deleteRecipe = async (id: string): Promise<void> => {
    await apiFetch(baseRecipeUrl + `/delete/${id}`, {
        method: "DELETE",
    });
}

export const getIngredients = async (query: string) => {
    const response = await apiFetch(baseIngredientUrl + `?search=${encodeURIComponent(query)}`, {
        method: "GET",
        auth: false,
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
        auth: "optional",
    });

    return response;
}