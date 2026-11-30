import CreateUserForm from "@/components/CreateUserForm"
import RecipeList from "@/components/RecipeList";
import type { Recipe, SpringBootPagination, Tag } from "@/domain/domain";
import { useAuth } from "@/hooks/AuthContext";
import { useRecipes } from "@/hooks/useRecipes";
import { useTags } from "@/hooks/useTags";
import { useEffect, useState } from "react";

export default function HomePage() {
    const [tag, setTags] = useState<SpringBootPagination<Tag> | null>(null);
    const [page, setPage] = useState(1);

    const {data, isPending, isError, error} = useRecipes();
    const getTags = useTags();
    const authStatus = useAuth();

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
                <RecipeList recipes = {recipes} loading = {isPending} page = {page} error = {error}></RecipeList>
            )}
        </div>
    );
}