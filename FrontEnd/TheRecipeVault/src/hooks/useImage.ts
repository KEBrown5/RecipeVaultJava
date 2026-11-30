import { getImage } from "@/lib/api";
import { useQuery } from "@tanstack/react-query";
import { useEffect, useState } from "react";

export function useImage(path: string | undefined) {
    const {data: blob, isLoading, isError} = useQuery({
        queryKey: ["image", path],
        queryFn: () => getImage(path!),
        enabled: !!path,
        staleTime: Infinity, // Image should have the same path forever unless manually changed
    });

    const [src, setSrc] = useState<string>();

    useEffect(() => {
        if (!blob) return;

        const url = URL.createObjectURL(blob);
        setSrc(url);
        return () => URL.revokeObjectURL(url); // Frees memory on unmount/change
    }, [blob]);

    return {src, isLoading, isError };
}