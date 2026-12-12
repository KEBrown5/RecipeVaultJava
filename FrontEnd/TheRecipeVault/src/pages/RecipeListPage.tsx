import RecipeList from "@/components/RecipeList";
import RecipePagination from "@/components/RecipePagination";
import { SearchInput } from "@/components/ui/SearchInput";
import { Select, SelectContent, SelectGroup, SelectItem, SelectLabel, SelectTrigger, SelectValue } from "@/components/ui/select";
import { type RecipeScope, type TagOption } from "@/domain/domain";
import { useRecipes } from "@/hooks/useRecipes";
import { useTags } from "@/hooks/useTags";
import { useEffect, useState } from "react";
import { useSearchParams } from "react-router";

// One page for every paginated recipe list (private, public, drafts).
// The list state lives in the URL query string (e.g. ?page=2), so refreshing, the back button
// and shared links all keep the user's place, and each route starts fresh on its own.
// Routes that need a logged-in user should be wrapped in <ProtectedRoute>.
// Far beyond any real list, but well under the offset where the backend overflows
const MAX_PAGE = 10_000;

interface RecipeListPageProps {
    scope: RecipeScope;
    emptyText: string;
}

export default function RecipeListPage({ scope, emptyText }: RecipeListPageProps) {
    const [searchParams, setSearchParams] = useSearchParams();

    // Tags belong to one user, so tag filtering is only offered on the user's own lists.
    // The public page skips fetching tags, since logged-out visitors have none
    const canFilterByTag = scope !== "public";
    const {data: tagData} = useTags(canFilterByTag);

    // Get the tag options to display to the user
    const tagOptions: TagOption[] = (tagData?.content ?? []).map((tag) => ({label: tag.name, value: tag.id}));

    // Tag options are being used here just because they fit the label/value
    const sortOptions: TagOption[] = [
        {label: "Newest", value: "createdAt,desc"},
        {label: "Oldest", value: "createdAt,asc"},
        {label: "TitleDesc", value: "title,desc"}
    ];

    // Get the chosen sort option from the url paramater
    const sortOption = sortOptions.find(o => o.value === searchParams.get("sort")) ?? null;

    // Spring's Pageable is 0-indexed, so the first page is 0. Garbage, negative or absurdly large values
    // fall back to 0 (huge pages overflow the backend's row offset and return a 500)
    const parsedPage = Number(searchParams.get("page"));
    const page = Number.isInteger(parsedPage) && parsedPage > 0 && parsedPage <= MAX_PAGE ? parsedPage : 0;

    // The selected tag also lives in the URL (?tag=<id>); a stray tag on the public page is ignored
    const tagId = canFilterByTag ? searchParams.get("tag") ?? undefined : undefined;

    // Two search values are used for debouncing purposes - One holds the new input,
    // and the other gets passed to the query after the debouncing period.
    const search = searchParams.get("search") ?? "";
    const [searchInput, setSearchInput] = useState(search);

    // Debounces search inputs for 300 ms. Otherwise the page would update on every
    // keystroke the user makes in the search box
    useEffect(() => {
        if (searchInput === search) return; // Nothing changed

        const timer = setTimeout(() => setSearchTerm(searchInput || null), 300);
        return () => clearTimeout(timer); // Another keystroke will cancel the pending write
    }, [searchInput]);

    // On page load, synchronizes whats in the search box with the current url state
    // Otherwise it could show a previous search in the box despite having none active in the url
    useEffect(() => {
        setSearchInput(search);
    }, [search]);

    const {data, isPending, isError, error} = useRecipes({ scope, page, tagId, sort: sortOption?.value ?? undefined, search });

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

    // null clears the filter
    const setTag = (newTag: string | null) => {
        setSearchParams(prev => {
            const next = new URLSearchParams(prev);
            if (newTag) {
                next.set("tag", newTag);
            } else {
                next.delete("tag");
            }
            // A different filter means a different list, so start again on its first page
            next.delete("page");
            return next;
        });
    };

    const setSortOption = (newOption: string | null) => {
        setSearchParams(prev => {
            const next = new URLSearchParams(prev);
            if (newOption) {
                next.set("sort", newOption);
            } else {
                next.delete("sort");
            }
            next.delete("page");
            return next;
        });
    };

    const setSearchTerm = (newTerm: string | null, replace = true) => {
        setSearchParams(prev => {
            const next = new URLSearchParams(prev);

            if (newTerm) {
                next.set("search", newTerm);
            } else {
                next.delete("search");
            }

            next.delete("page");
            return next;
        }, {replace});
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

    let recipes = data?.content ?? [];

    return (
        <div className = "flex flex-col p-3 md:p-5">
            <div className = "flex">
                {canFilterByTag && (
                    <Select
                        items = {[{label: "All tags", value: null}, ...tagOptions]}
                        value = {tagId ?? null}
                        onValueChange = {(value) => setTag(value as string | null)}
                    >
                        <SelectTrigger className = "w-full max-w-48">
                            <SelectValue/>
                        </SelectTrigger>
                        <SelectContent>
                            <SelectGroup>
                                <SelectLabel>Tags</SelectLabel>
                                {/* value null clears the filter */}
                                <SelectItem value = {null}>All tags</SelectItem>
                                {tagOptions.map((item) => (
                                    <SelectItem key = {item.value} value = {item.value}>
                                        {item.label}
                                    </SelectItem>
                                ))}
                            </SelectGroup>
                        </SelectContent>
                    </Select>
                )}
    
                <Select 
                    items = {[{label: "Sort by", value: null}, ...sortOptions]}
                    value = {sortOption ?? null}
                    onValueChange={(value) => setSortOption(value as string | null)}
                >
                    <SelectTrigger className = "w-full max-w-48">
                        <SelectValue></SelectValue>
                    </SelectTrigger>
                    <SelectContent>
                        <SelectGroup>
                            <SelectLabel>Sort By</SelectLabel>
                            <SelectItem value = {null}>None</SelectItem>
                            {sortOptions.map((item) => (
                                <SelectItem key = {item.value} value = {item.value}>
                                    {item.label}
                                </SelectItem>
                            ))}
                        </SelectGroup>
                    </SelectContent>
                </Select>
                <SearchInput
                    className = "mx-2 w-full max-w-64"
                    placeholder = "Search recipes..."
                    value = {searchInput}
                    onChange = {(e) => setSearchInput(e.target.value)}
                />
            </div>

            {recipes.length === 0 ? (
                <div className = "flex justify-center">
                    <p>{emptyText}</p>
                </div>
            )
            : (
                <RecipeList recipes = {recipes} scope = {scope} />
            )}
            <RecipePagination page = {page} totalPages = {data.totalPages} onPageChange = {setPage}/>
        </div>
    );
}
