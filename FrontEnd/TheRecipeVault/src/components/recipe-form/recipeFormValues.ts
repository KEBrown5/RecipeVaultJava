import { PublicityStatusEnum, type CreateRecipeRequest, type GetRecipeDetailsResponse, type RecipeStatus } from "@/domain/domain";

// What the form holds: the request fields, minus what the form doesn't edit directly
// (status comes from the clicked submit button, imageUrl is set by the backend),
// plus the selected image file
export type RecipeFormValues = Omit<CreateRecipeRequest, "imageUrl" | "status"> & {
    image?: FileList;
};

// Starting values for a brand new recipe
export const emptyRecipe: RecipeFormValues = {
    title: "",
    description: "",
    servings: 1,
    prepTime: 0,
    cookTime: 0,
    publicity: PublicityStatusEnum.PRIVATE,
    tagIds: [],
    steps: [{ name: "", description: "" }],
    recipeIngredients: [{ name: "", quantity: 0, unit: "" }],
};

// Converts a fetched recipe into the form's shape. Anything the backend doesn't
// send yet falls back to the blank values
export const toFormValues = (recipe: GetRecipeDetailsResponse): RecipeFormValues => ({
    title: recipe.title,
    description: recipe.description ?? "",
    servings: recipe.servings,
    prepTime: recipe.prepTime,
    cookTime: recipe.cookTime,
    publicity: recipe.publicity ?? emptyRecipe.publicity,
    tagIds: recipe.tags?.map(tag => tag.id) ?? [],
    steps: recipe.steps?.length ? recipe.steps : emptyRecipe.steps,
    recipeIngredients: recipe.recipeIngredients?.length ? recipe.recipeIngredients : emptyRecipe.recipeIngredients,
});

// Converts the form back into the request body. The image file travels separately
export const toRequest = (values: RecipeFormValues, status: RecipeStatus): CreateRecipeRequest => {
    const request = { ...values, status };
    delete request.image;
    return request;
};
