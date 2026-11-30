import RecipeList from "@/components/RecipeList";
import RecipePagination from "@/components/RecipePagination";
import { useRecipes } from "@/hooks/useRecipes";
import { useEffect, useState } from "react";

// Lists the current user's draft recipes.
// The route is wrapped in <ProtectedRoute>, and the backend only returns drafts owned by the token's user
export default function DraftPage() {
    // Spring's Pageable is 0-indexed, so the first page is 0
    const [page, setPage] = useState(0);

    const {data, isPending, isError, error} = useRecipes({ scope: "drafts", page });

    // If the current page no longer exists (e.g. its last draft was published or deleted), step back to the last real page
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
            {recipes.length === 0 ? (<p>No Drafts</p>)
            : (
                <RecipeList recipes = {recipes} loading = {isPending} page = {page} error = {null}></RecipeList>
            )}
            <RecipePagination page = {page} totalPages = {data.totalPages} onPageChange = {setPage} />
        </div>
    );
}
