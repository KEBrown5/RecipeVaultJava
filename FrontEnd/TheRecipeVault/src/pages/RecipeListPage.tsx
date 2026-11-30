import RecipeList from "@/components/RecipeList";
import RecipePagination from "@/components/RecipePagination";
import type { RecipeScope } from "@/domain/domain";
import { useRecipes } from "@/hooks/useRecipes";
import { useEffect } from "react";
import { useSearchParams } from "react-router";

// One page for every paginated recipe list (private, public, drafts).
// The list state lives in the URL query string (e.g. ?page=2), so refreshing, the back button
// and shared links all keep the user's place, and each route starts fresh on its own.
// Routes that need a logged-in user should be wrapped in <ProtectedRoute>.
interface RecipeListPageProps {
    scope: RecipeScope;
    emptyText: string;
}

export default function RecipeListPage({ scope, emptyText }: RecipeListPageProps) {
    const [searchParams, setSearchParams] = useSearchParams();

    // Spring's Pageable is 0-indexed, so the first page is 0. Garbage or negative values fall back to 0
    const parsedPage = Number(searchParams.get("page"));
    const page = Number.isInteger(parsedPage) && parsedPage > 0 ? parsedPage : 0;

    const {data, isPending, isError, error} = useRecipes({ scope, page });

    const setPage = (newPage: number, replace = false) => {
        setSearchParams(prev => {
            const next = new URLSearchParams(prev);
            // Leave page 0 out of the URL to keep it clean
            if (newPage > 0) {
                next.set("page", String(newPage));
            } else {
                next.delete("page");
            }
            return next;
        }, { replace });
    };

    // If the current page no longer exists (e.g. its last recipe was deleted), step back to the last real page.
    // replace: true so this correction doesn't add an extra entry to the browser history
    useEffect(() => {
        if (data && page > 0 && page >= data.totalPages) {
            setPage(Math.max(data.totalPages - 1, 0), true);
        }
    // setPage is recreated every render, but only data and page should trigger this
    // eslint-disable-next-line react-hooks/exhaustive-deps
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
            {recipes.length === 0 ? (<p>{emptyText}</p>)
            : (
                <RecipeList recipes = {recipes} />
            )}
            <RecipePagination page = {page} totalPages = {data.totalPages} onPageChange = {setPage} />
        </div>
    );
}
