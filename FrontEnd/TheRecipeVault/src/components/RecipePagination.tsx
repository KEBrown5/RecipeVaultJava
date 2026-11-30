import type { MouseEvent } from "react";
import {
    Pagination,
    PaginationContent,
    PaginationItem,
    PaginationNext,
    PaginationPrevious,
} from "./ui/pagination";

// Previous / Next controls for a Spring paginated list.
// page is 0-indexed to match Spring's Pageable, but shown to the user starting at 1
interface RecipePaginationProps {
    page: number;
    totalPages: number;
    onPageChange: (page: number) => void;
}

export default function RecipePagination({ page, totalPages, onPageChange }: RecipePaginationProps) {
    // Nothing to page through
    if (totalPages <= 1) {
        return null;
    }

    const isFirst = page <= 0;
    const isLast = page >= totalPages - 1;
    const disabledClass = "pointer-events-none opacity-50";

    // The shadcn links render <a> tags, so stop the "#" href from jumping the page
    const goTo = (e: MouseEvent, target: number) => {
        e.preventDefault();
        onPageChange(target);
    };

    return (
        <Pagination className = "mt-4">
            <PaginationContent>
                <PaginationItem>
                    <PaginationPrevious
                        href = "#"
                        aria-disabled = {isFirst}
                        className = {isFirst ? disabledClass : undefined}
                        onClick = {(e) => goTo(e, page - 1)}
                    />
                </PaginationItem>
                <PaginationItem>
                    <span className = "px-3 text-sm">Page {page + 1} of {totalPages}</span>
                </PaginationItem>
                <PaginationItem>
                    <PaginationNext
                        href = "#"
                        aria-disabled = {isLast}
                        className = {isLast ? disabledClass : undefined}
                        onClick = {(e) => goTo(e, page + 1)}
                    />
                </PaginationItem>
            </PaginationContent>
        </Pagination>
    );
}
