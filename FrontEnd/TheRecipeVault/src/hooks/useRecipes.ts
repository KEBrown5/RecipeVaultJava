import { createRecipe, getRecipe, getRecipes } from '@/lib/api'
import {
  useQuery,
  useMutation,
  useQueryClient,
  QueryClient,
  QueryClientProvider,
} from '@tanstack/react-query'

// In tanstack, queries are used for fetching data - Use for GET requests
// Meanwhile, mutations are used for writing data - Use for creating, updating, deleting requests

export const recipeKeys = {
    all: ["recipes"] as const,
    list: () => [...recipeKeys.all, "list"] as const,
    detail: (id: string) => [...recipeKeys.all, "detail", id] as const,
};

// TanStack supports paginated queries, so this should be updated at some point to fit that
export function useRecipes() {
    return useQuery({queryKey: recipeKeys.list(), queryFn: getRecipes});
}

export function useRecipe(id: string) {
    return useQuery({queryKey: recipeKeys.detail(id), queryFn: () => getRecipe(id)});
}

export function useCreateRecipe() {
    const queryClient = useQueryClient();
    return useMutation({mutationFn: createRecipe, onSuccess: () => queryClient.invalidateQueries({queryKey: recipeKeys.all})});
}

export function useUpdateRecipe() {

}

export function useDeleteRecipe() {

}