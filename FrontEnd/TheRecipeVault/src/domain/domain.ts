export interface Recipe {
    id: string;
    title: string;
    description?: string;
    servings: number;
    preptime: number;
    cooktime: number;
    createdAt?: Date;
    updatedAt?: Date;
    imageUrl?: string;
    status: RecipeStatus;
    publicity: PublicityStatusEnum;
    publisher: User;
    tags?: string[];
}

export enum RecipeStatus {
    DRAFT = "DRAFT",
    PUBLISHED = "PUBLISHED",
}

export enum PublicityStatusEnum {
    PUBLIC = "PUBLIC",
    PRIVATE = "PRIVATE",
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
    publisher: User;
    tags?: string[] | null;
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

export interface UpdateRecipeRequest {
    id: string;
    title: string;
    description: string;
    servings: number;
    prepTime: number;
    cookTime: number;
    imageUrl: string;
    status: RecipeStatus;
}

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

export interface GetRecipeDetailsResponse {
    id: string;
    title: string;
    description: string;
    servings: number;
    prepTime: number;
    cookTime: number;
    imageUrl: string;
    createdAt: Date;
    updatedAt: Date;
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