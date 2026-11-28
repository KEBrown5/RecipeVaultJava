import type { CreateTagRequest } from '@/domain/domain';
import { createTag, getTags } from '@/lib/api';
import {
  useQuery,
  useMutation,
  useQueryClient,
  QueryClient,
  QueryClientProvider,
} from '@tanstack/react-query'

export const tagKeys = {
    all: ["tags"] as const,
    list: () => [...tagKeys.all, "list"] as const,
    detail: (id: string) => [...tagKeys.all, "detail", id] as const,
};

export function useTags() {
    return useQuery({queryKey: tagKeys.list(), queryFn: getTags});
}

export function useCreateTag() {
  const queryClient = useQueryClient();
  return useMutation({mutationFn: createTag, onSuccess: () => queryClient.invalidateQueries({queryKey: tagKeys.all})});
}

