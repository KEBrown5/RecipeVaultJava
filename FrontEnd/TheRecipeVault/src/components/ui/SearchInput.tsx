import type { ComponentProps } from "react";
import { Search } from "lucide-react";
import { cn } from "@/lib/utils";
import { Input } from "./input";

type SearchInputProps = ComponentProps<typeof Input>;

// A text input with a magnifying-glass icon inside it.
// Accepts every Input prop; className styles the wrapper so callers can set the width
export function SearchInput({ className, ...props }: SearchInputProps) {
    return (
        <div className={cn("relative", className)}>
            <Search className="pointer-events-none absolute top-1/2 left-2.5 size-4 -translate-y-1/2 text-muted-foreground" />
            <Input type="search" className="pl-8" {...props} />
        </div>
    );
}
