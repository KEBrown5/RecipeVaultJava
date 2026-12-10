import RecipeImage from "@/components/RecipeImage";
import { Button } from "@/components/ui/button";
import { Card, CardContent, CardHeader, CardTitle } from "@/components/ui/card";
import { useAuth } from "@/hooks/AuthContext";
import { useDeleteRecipe, useRecipe, useUpdateRecipe } from "@/hooks/useRecipes";
import { useNavigate, useParams } from "react-router"

// Page for viewing individual recipes
interface RecipePageProps {
    // Set by the route: /public/recipes/:id is public, /recipes/:id is private (includes drafts)
    scope: "public" | "private";
}

export default function RecipePage({ scope }: RecipePageProps) {
    const {id} = useParams<{id: string}>();
    const navigate = useNavigate();
    const auth = useAuth();
    const {data, isPending, isError, error} = useRecipe(id, scope);
    const deleteRecipe = useDeleteRecipe();

    const handleDelete = () => {
        if (!data) return;

        if (!confirm(`Delete "${data.title}"? This can't be undone.`)) return;

        deleteRecipe.mutate(data.id, {
            onSuccess: () => navigate("/"),
            onError: (err) => alert(`Couldn't delete recipe: ${err.message}`),
        });
    };

    if (isError) {
        return(
            <p>Error loading recipe: {error.message}</p>
        );
    }

    if (isPending) {
        return (
            <p>Loading...</p>
        );
    }

    if (!data) {
        return (
            <p>Data could not be found</p>
        );
    }

    // Public recipes from other users can be viewed, but only the owner can edit or delete them
    const isOwner = !!auth.user && data.publisher?.id === auth.user.id;

    return (
        // Phones: full width with a small side gutter, header and image stacked.
        // md: and up: the original 3/4-width side-by-side layout
        <Card className = "mx-4 md:mx-auto md:w-3/4 justify-self-center">
            <CardHeader className = "flex w-full flex-col gap-3 md:flex-row">
                <div className = "flex flex-wrap items-end gap-x-2">
                    <CardTitle className = "text-3xl md:text-5xl">{data.title}</CardTitle>
                    <p className = "mb-1">By {data.publisher?.username}</p>
                </div>
                <div className = "flex flex-1 md:justify-end gap-2">
                    {isOwner && <Button onClick = {() => navigate(`/recipes/${data.id}/edit`)}>Edit</Button>}
                    {isOwner && <Button variant = "destructive" disabled = {deleteRecipe.isPending} onClick = {handleDelete}>Delete</Button>}
                </div>
            </CardHeader>
            <CardContent>
                <div className = "flex flex-col gap-3 md:flex-row md:gap-1">
                    <div className = "w-full max-w-sm self-center md:w-1/4 md:max-w-none md:self-auto aspect-square shrink-0 overflow-hidden">
                        <RecipeImage path = {data.imageUrl}></RecipeImage>
                    </div>
                    <div className = "w-full md:w-3/4 flex flex-col gap-3 md:gap-0">
                        <div>
                            <p className = "text-base md:text-xl">{data.description}</p>
                        </div>
                        <div className = "mt-auto">
                            <p className = "text-lg md:text-2xl">Servings: {data.servings}</p>
                            <p className = "text-lg md:text-2xl">Prep Time: {data.prepTime}</p>
                            <p className = "text-lg md:text-2xl">Cook Time: {data.cookTime}</p>
                        </div>
                    </div>
                </div>

                <hr className = "w-full my-1"></hr>

                <div>
                    <h2 className = "text-xl md:text-2xl">Ingredients</h2>
                    <ul className = "list-disc pl-6">
                        {data.recipeIngredients?.map((ingredient, i) => (
                            <li key = {i} className = "text-lg md:text-2xl">
                                {ingredient.quantity} {ingredient.unit} {ingredient.name} 
                            </li>
                        ))}
                    </ul>
                </div>

                <hr className = "w-full my-1"></hr>

                <div>
                    <h2 className = "text-xl md:text-2xl">Instructions</h2>
                    <ol className = "list-decimal pl-5">
                        {data.steps?.map((step, i) => (
                            <li key = {i} className = "text-base md:text-xl">
                                {step.name} {step.description}
                            </li>
                        ))}
                    </ol>
                </div>
            </CardContent>
        </Card>
    )
}

