import RecipeList from "@/components/RecipeList";
import RecipePagination from "@/components/RecipePagination";
import { useRecipes } from "@/hooks/useRecipes";
import { useEffect, useState } from "react";

// Lists every published recipe from all users
export default function PublicRecipePage() {
    // Spring's Pageable is 0-indexed, so the first page is 0
    const [page, setPage] = useState(0);

    const {data, isPending, isError, error} = useRecipes({ scope: "public", page });

    // If the current page no longer exists (e.g. its last recipe was removed), step back to the last real page
    useEffect(() => {
        if (data && page > 0 && page >= data.totalPages) {
            setPage(Math.max(data.totalPages - 1, 0));
        }
    }, [data, page]);

    if (isPending) {
        return <p>Loading...</p>
    }

    if (isError) {
        return <p>Error: {error.message}</p>
    }

    const recipes = data.content;

    return (
        <div className = "flex flex-col p-5">
            {recipes.length === 0 ? (<p>No Public Recipes</p>)
            : (
                <RecipeList recipes = {recipes} loading = {isPending} page = {page} error = {null}></RecipeList>
            )}
            <RecipePagination page = {page} totalPages = {data.totalPages} onPageChange = {setPage} />
        </div>
    );
}
