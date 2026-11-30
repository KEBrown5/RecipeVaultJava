import CreateUserForm from "@/components/CreateUserForm"
import RecipeList from "@/components/RecipeList";
import RecipePagination from "@/components/RecipePagination";
import type { Recipe, SpringBootPagination, Tag } from "@/domain/domain";
import { useAuth } from "@/hooks/AuthContext";
import { useRecipes } from "@/hooks/useRecipes";
import { useTags } from "@/hooks/useTags";
import { useEffect, useState } from "react";

export default function HomePage() {
    const [tag, setTags] = useState<SpringBootPagination<Tag> | null>(null);
    // Spring's Pageable is 0-indexed, so the first page is 0
    const [page, setPage] = useState(0);

    const {data, isPending, isError, error} = useRecipes({ scope: "private", page });
    const getTags = useTags();
    const authStatus = useAuth();

    // If the current page no longer exists (e.g. its last recipe was deleted), step back to the last real page
    useEffect(() => {
        if (data && page > 0 && page >= data.totalPages) {
            setPage(Math.max(data.totalPages - 1, 0));
        }
    }, [data, page]);

    // Check for auth status first
    // If no user is logged in, we can't query for their recipes
    if (!authStatus.isAuthenticated) {
        return <p>User Not Authenticated</p>
    }

    // Then check if the TanStack query is still pending
    if (isPending) {
        return <p>Loading...</p>
    }

    if (isError) {
        return <p>Error: {error.message}</p>
    }

    const recipes = data.content;

    return (
        <div className = "flex flex-col p-5">
            {/* If recipes is null, say there are no recipes */}
            {recipes === null || recipes.length === 0 ? (<p>No Recipes</p>) 
            : ( 
                <RecipeList recipes = {recipes} loading = {isPending} page = {page} error = {null}></RecipeList>
            )}
            <RecipePagination page = {page} totalPages = {data.totalPages} onPageChange = {setPage} />
        </div>
    );
}