export interface Recipe {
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
    publisher?: Pick<User, "id" | "username">;
    tags?: Tag[];
    steps?: Step[];
    recipeIngredients?: RecipeIngredientRequest[];
}

// Which list of recipes to fetch; the API layer maps each scope to its backend endpoint
export type RecipeScope = "private" | "public" | "drafts";

export interface RecipeFilters {
    scope: RecipeScope;
    page?: number;
    size?: number;
    tagId?: string; // only used by the user's own lists (private, drafts); tags are per user
    sort?: string; // Spring sort string, e.g. "createdAt,desc"
    search?: string; // Search query for filtering recipes by title or description
}

export interface Tag {
    id: string;
    name: string;
}

// A tag shaped for select components; value is the tag's id
export interface TagOption {
    label: string;
    value: string;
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

// Create recipe request does not take in an image url. Instead, the 
// image is sent seperately as a part in multipart/form-data
export interface CreateRecipeRequest {
    title: string;
    description?: string;
    servings: number;
    prepTime: number;
    cookTime: number;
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
    publicity: PublicityStatusEnum;
    tags: Tag[];
    steps: Step[];
    recipeIngredients: RecipeIngredientRequest[];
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

export interface UpdateUserRequest {
    username: string;
    email: string;
}

export interface UpdatePasswordRequest {
    password: string;
    confirmPassword: string;
}

export interface CreateTagRequest {
    name: string;
}

export interface UpdateTagRequest {
    id: string;
    name: string;
}