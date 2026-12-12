import { useState } from "react";
import { Tag as TagIcon } from "lucide-react";
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from "@/components/ui/card";
import { SearchInput } from "@/components/ui/SearchInput";
import { NewTagForm } from "@/components/tags/NewTagForm";
import { TagRow } from "@/components/tags/TagRow";
import type { Tag, UpdateTagRequest } from "@/domain/domain";
import { useDeleteTag, useEditTag, useTags } from "@/hooks/useTags";

// Layout for managing the user's tags:
//   header  - title and tag count
//   toolbar - "new tag" form on one side, a filter box on the other
//   list    - one card holding a divided row per tag (see TagRow)
export default function TagManagerPage() {
    const { data, isPending, isError, error } = useTags();
    const editTag = useEditTag();
    const deleteTag = useDeleteTag();
    const [filter, setFilter] = useState("");

    const tags = data?.content ?? [];
    const visibleTags = tags
        .filter(tag => tag.name.toLowerCase().includes(filter.trim().toLowerCase()))
        .sort((a, b) => a.name.localeCompare(b.name));

    const tagNames = tags.map(t => t.name);

    // Both handlers rethrow on failure so TagRow can show the error and stay in its current mode
    const handleRename = async (tag: Tag, newName: string) => {
        const updateTagRequest: UpdateTagRequest = {
            id: tag.id,
            name: newName
        };

        await editTag.mutateAsync(updateTagRequest);
    };

    const handleDelete = async (tag: Tag) => {
        await deleteTag.mutateAsync(tag.id);
    };

    return (
        <div className = "mx-auto flex w-full max-w-2xl flex-col gap-6 p-3 md:p-5">
            <div>
                <h1 className = "text-4xl font-semibold">Your Tags</h1>
                <p className = "text-muted-foreground">
                    {isPending ? "Loading..." : `${tags.length} ${tags.length === 1 ? "tag" : "tags"}`}
                </p>
            </div>

            <div className = "flex flex-col gap-3 sm:flex-row sm:items-start sm:justify-between">
                <NewTagForm existingNames = {tagNames} />

                <SearchInput
                    className = "sm:w-56"
                    placeholder = "Filter tags..."
                    value = {filter}
                    onChange = {e => setFilter(e.target.value)}
                />
            </div>

            <Card className = "py-0">
                {isPending ? (
                    <CardContent className = "py-8 text-center text-muted-foreground">Loading tags...</CardContent>
                ) : isError ? (
                    <CardContent className = "py-8 text-center text-destructive">Error: {error.message}</CardContent>
                ) : tags.length === 0 ? (
                    <EmptyState />
                ) : visibleTags.length === 0 ? (
                    <CardContent className = "py-8 text-center text-muted-foreground">
                        No tags match "{filter}"
                    </CardContent>
                ) : (
                    <ul className = "divide-y">
                        {visibleTags.map(tag => (
                            <TagRow
                                key = {tag.id}
                                tag = {tag}
                                existingNames = {tagNames}
                                onRename = {handleRename}
                                onDelete = {handleDelete}
                            />
                        ))}
                    </ul>
                )}
            </Card>
        </div>
    );
}

function EmptyState() {
    return (
        <CardHeader className = "items-center py-10 text-center">
            <TagIcon className = "mx-auto size-8 text-muted-foreground" />
            <CardTitle>No tags yet</CardTitle>
            <CardDescription>
                Create one above, or add tags while editing a recipe.
            </CardDescription>
        </CardHeader>
    );
}
