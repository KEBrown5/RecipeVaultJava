import type { RecipeFilters } from '@/domain/domain'
import { createRecipe, deleteRecipe, getRecipe, getRecipes, updateRecipe } from '@/lib/api'
import {
  useQuery,
  useMutation,
  useQueryClient,
  keepPreviousData,
} from '@tanstack/react-query'

// In tanstack, queries are used for fetching data - Use for GET requests
// Meanwhile, mutations are used for writing data - Use for creating, updating, deleting requests
export const recipeKeys = {
    all: ["recipes"] as const,
    lists: () => [...recipeKeys.all, "list"] as const,
    list: (filters: RecipeFilters) => [...recipeKeys.lists(), filters] as const,
    detail: (id: string, scope?: "public" | "private") => scope ? 
    [...recipeKeys.all, "detail", id, scope] as const :
    [...recipeKeys.all, "detail", id] as const,
};

export function useRecipes(filters: RecipeFilters) {
    return useQuery({
        queryKey: recipeKeys.list(filters), 
        queryFn: () => getRecipes(filters),
        placeholderData: keepPreviousData // Keeps old page on screen while next one is fetched
    });
}

// Only fetches when an id is given, so the create page can call it with no id
export function useRecipe(id: string | undefined, scope: "public" | "private") {
    return useQuery({queryKey: recipeKeys.detail(id ?? "", scope), queryFn: () => getRecipe(id!, scope), enabled: !!id});
}

export function useCreateRecipe() {
    const queryClient = useQueryClient();
    return useMutation({mutationFn: createRecipe, onSuccess: () => queryClient.invalidateQueries({queryKey: recipeKeys.all})});
}

export function useUpdateRecipe() {
    const queryClient = useQueryClient();
    // recipeKeys.all covers both the list and every detail query
    return useMutation({mutationFn: updateRecipe, onSuccess: () => queryClient.invalidateQueries({queryKey: recipeKeys.all})});
}

export function useDeleteRecipe() {
    const queryClient = useQueryClient();
    return useMutation({
        mutationFn: deleteRecipe,
        // The second argument is whatever was passed to mutate(), here the id
        onSuccess: (_data, id) => {
            // Drop the deleted recipe's cached detail query instead of refetching it (it would 404)
            queryClient.removeQueries({ queryKey: recipeKeys.detail(id) });
            // Refetch the list so the recipe disappears from it
            queryClient.invalidateQueries({ queryKey: recipeKeys.lists() });
        },
    });
}