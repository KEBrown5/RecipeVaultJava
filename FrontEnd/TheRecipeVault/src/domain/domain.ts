export interface Recipe {
    id: string;
    title: string;
    description?: string;
    servings: number;
    prepTime: number;
    cookTime: number;
    createdAt?: Date;
    updatedAt?: Date;
    imageUrl?: string;
    status: RecipeStatus;
    publicity: PublicityStatusEnum;
    publisher: User;
    tags?: string[];
}

export interface Tag {
    id: string;
    name: string;
}

export enum RecipeStatus {
    DRAFT = "DRAFT",
    PUBLISHED = "PUBLISHED",
}

export enum PublicityStatusEnum {
    PUBLIC = "PUBLIC",
    PRIVATE = "PRIVATE",
}

export interface Step {
    name: string;
    description: string
}

export interface Ingredient {
    id: string;
    name: string;
    notes: string | null;
}

export interface RecipeIngredient {
    ingredientId: Ingredient["id"]; // the [] brackets aren't an array but instead an indexed access type
    recipeId: number;               // Basically a reference to a field of another obj, which is useful for database relations
    quantity: number;
    unit: string;
}

export interface RecipeIngredientRequest {
    // ingredientId?: Ingredient["id"]; // set only when an existing ingredient is picked
    name: string;                    // what the user selected or typed
    quantity: number;
    unit: string;
    // Don't need to send in recipeId as it will be derived
}

export interface CreateRecipeRequest {
    title: string;
    description?: string;
    servings: number;
    prepTime: number;
    cookTime: number;
    imageUrl?: string;
    status: RecipeStatus;
    publicity: PublicityStatusEnum;
    tagIds?: string[];               // IDs of existing tags (new tags are created through POST /tags first)
    steps: Step[];
    recipeIngredients: RecipeIngredientRequest[];
}

export interface CreateRecipeResponse {
    id: string;
    title: string;
    description: string;
    servings: number;
    prepTime: number;
    cookTime: number;
    imageUrl: string;
    status: RecipeStatus;
    createdAt: Date;
    updatedAt: Date;
}

// Same body as create; the recipe's id goes in the URL, and imageUrl is always set by the backend
export type UpdateRecipeRequest = CreateRecipeRequest;

export interface UpdateRecipeResponse {
    id: string;
    title: string;
    description: string;
    servings: number;
    prepTime: number;
    cookTime: number;
    imageUrl: string;
    status: RecipeStatus;
    createdAt: Date;
    updatedAt: Date;
}

// Matches the backend's RecipeDto (GET /recipes/{id}).
// steps, recipeIngredients, tags and publicity are optional because the backend
// doesn't send them yet - the edit page uses them as soon as it does
export interface GetRecipeDetailsResponse {
    id: string;
    title: string;
    description?: string;
    servings: number;
    prepTime: number;
    cookTime: number;
    imageUrl?: string;
    status: RecipeStatus;
    createdAt: Date;
    updatedAt: Date;
    publicity?: PublicityStatusEnum;
    tags?: Tag[];
    steps?: Step[];
    recipeIngredients?: RecipeIngredientRequest[];
}

export interface SpringBootPagination<T> {
  content: T[]; // The actual data items for the current page
  pageable: {
    sort: {
      empty: boolean;
      sorted: boolean;
      unsorted: boolean;
    };
    offset: number;
    pageNumber: number;
    pageSize: number;
    paged: boolean;
    unpaged: boolean;
  };
  last: boolean; // Whether this is the last page
  totalElements: number; // Total number of items across all pages
  totalPages: number; // Total number of pages
  size: number; // Page size (items per page)
  number: number; // Current page number (zero-based)
  sort: {
    empty: boolean;
    sorted: boolean;
    unsorted: boolean;
  };
  first: boolean; // Whether this is the first page
  numberOfElements: number; // Number of items in the current page
  empty: boolean; // Whether the current page has no items
}

export interface User {
    id: string;
    username: string;
    email: string;
    password: string;
}

export interface UserLoginRequest {
    email: string;
    password: string;
}

export interface CreateUserRequest {
    username: string;
    email: string;
    password: string;
    passwordConfirm: string;
}

export interface CreateTagRequest {
    name: string;
}