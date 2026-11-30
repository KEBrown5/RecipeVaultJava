import type { SpringBootPagination, Tag } from '@/domain/domain';
import { createTag, getTags } from '@/lib/api';
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query'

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
