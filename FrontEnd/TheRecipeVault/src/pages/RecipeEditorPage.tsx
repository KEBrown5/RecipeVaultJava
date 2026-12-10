// Used for both creating a recipe and editing it.
// /createRecipe has no id, so the form starts blank.
// /recipes/:id/edit has an id, so the recipe is fetched from the private endpoint and the form is filled with it.

import { useNavigate, useParams } from "react-router";
import type { RecipeStatus } from "@/domain/domain";
import { useCreateRecipe, useRecipe, useUpdateRecipe } from "@/hooks/useRecipes";
import RecipeForm from "@/components/recipe-form/RecipeForm";
import { emptyRecipe, toFormValues, toRequest, type RecipeFormValues } from "@/components/recipe-form/recipeFormValues";

export default function RecipeEditorPage() {
    const { id } = useParams<{ id: string }>();
    const isEditing = !!id;
    const navigate = useNavigate();

    const { data: recipe, isPending, isError } = useRecipe(id, "private");
    const createRecipe = useCreateRecipe();
    const updateRecipe = useUpdateRecipe();

    const save = async (values: RecipeFormValues, status: RecipeStatus) => {
        const request = toRequest(values, status);
        const image = values.image?.[0];   // undefined keeps the current image when editing
        if (isEditing) {
            await updateRecipe.mutateAsync({ id, recipe: request, image });
        } else {
            await createRecipe.mutateAsync({ recipe: request, image });
        }
        navigate("/");
    };

    // The form only mounts once the recipe has loaded, so its defaultValues are already filled in
    if (isEditing && isPending) return <p className="text-center">Loading recipe...</p>;
    if (isEditing && isError) return <p className="text-center">Couldn't load this recipe.</p>;

    return (
        <RecipeForm
            defaultValues={recipe ? toFormValues(recipe) : emptyRecipe}
            existingImagePath={recipe?.imageUrl}
            publishLabel={isEditing ? "Save & publish" : "Publish"}
            onSubmit={save}
        />
    );
}
