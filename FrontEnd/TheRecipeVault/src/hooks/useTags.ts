import type { SpringBootPagination, Tag } from '@/domain/domain';
import { createTag, deleteTag, editTag, getTags } from '@/lib/api';
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query'
import { recipeKeys } from './useRecipes';

export const tagKeys = {
    all: ["tags"] as const,
    list: () => [...tagKeys.all, "list"] as const,
    detail: (id: string) => [...tagKeys.all, "detail", id] as const,
};

// enabled: false skips the fetch, e.g. on pages that can be viewed while logged out
export function useTags(enabled = true) {
    return useQuery({queryKey: tagKeys.list(), queryFn: getTags, enabled});
}

export function useCreateTag() {
    const queryClient = useQueryClient();
    return useMutation({
        mutationFn: createTag,
        onSuccess: (created: Tag) => {
            // Put the new tag in the cached list right away so the picker can show its name
            // without waiting for the refetch below
            queryClient.setQueryData<SpringBootPagination<Tag>>(tagKeys.list(), old =>
                old ? { ...old, content: [...old.content, created] } : old,
            );
            queryClient.invalidateQueries({queryKey: tagKeys.all});
        },
    });
}

// Recipes carry their own copy of their tags, so renaming or deleting a tag
// also has to refresh any cached recipe lists and details
export function useEditTag() {
    const queryClient = useQueryClient();
    return useMutation({
        mutationFn: editTag,
        onSuccess: () => {
            queryClient.invalidateQueries({queryKey: tagKeys.all});
            queryClient.invalidateQueries({queryKey: recipeKeys.all});
        },
    });
}

export function useDeleteTag() {
    const queryClient = useQueryClient();
    return useMutation({
        mutationFn: deleteTag,
        onSuccess: () => {
            queryClient.invalidateQueries({queryKey: tagKeys.all});
            queryClient.invalidateQueries({queryKey: recipeKeys.all});
        },
    });
}
