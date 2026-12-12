import { useState, type FormEvent } from "react";
import { Link } from "react-router";
import { Check, Pencil, Tag as TagIcon, Trash2, X } from "lucide-react";
import { Button } from "@/components/ui/button";
import { Input } from "@/components/ui/input";
import { FieldError } from "@/components/ui/FormField";
import type { Tag } from "@/domain/domain";
import { ApiError } from "@/lib/apiFetch";

type RowMode = "view" | "rename" | "confirmDelete";

interface TagRowProps {
    tag: Tag;
    existingNames: string[]; // every tag name the user has, used to reject duplicates before calling the backend
    onRename: (tag: Tag, newName: string) => Promise<void>; // should throw on failure
    onDelete: (tag: Tag) => Promise<void>; // should throw on failure
}

// ApiError carries the backend's message (e.g. "Tag already exists");
// anything else means the request never got a response
const errorText = (err: unknown) =>
    err instanceof ApiError ? err.message : "Couldn't reach the server. Please try again.";

// One tag in the tag manager list. The row switches between view, rename and
// confirm-delete modes in place, so there are no modals. The name stays on the left
// and the actions on the right in every mode, so the row doesn't jump around.
// A rename or delete keeps the row in its mode until the request succeeds, and shows the error if it fails
export function TagRow({ tag, existingNames, onRename, onDelete }: TagRowProps) {
    const [mode, setMode] = useState<RowMode>("view");
    const [draftName, setDraftName] = useState(tag.name);
    const [isSaving, setIsSaving] = useState(false);
    const [errorMessage, setErrorMessage] = useState<string>();

    const changeMode = (next: RowMode) => {
        setErrorMessage(undefined);
        setMode(next);
    };

    const startRename = () => {
        setDraftName(tag.name);
        changeMode("rename");
    };

    const submitRename = async (e: FormEvent) => {
        e.preventDefault();
        const trimmed = draftName.trim();
        if (!trimmed || trimmed === tag.name) {
            changeMode("view");
            return;
        }

        // Skip this tag's own name, so changing only its capitalisation is allowed
        const lower = trimmed.toLowerCase();
        if (existingNames.some(n => n !== tag.name && n.toLowerCase() === lower)) {
            setErrorMessage(`You already have a tag called "${trimmed}"`);
            return;
        }

        setIsSaving(true);
        try {
            await onRename(tag, trimmed);
            changeMode("view");
        } catch (err) {
            setErrorMessage(errorText(err));
        } finally {
            setIsSaving(false);
        }
    };

    const confirmDelete = async () => {
        setIsSaving(true);
        try {
            await onDelete(tag);
            // On success the tag list refetches and this row unmounts
        } catch (err) {
            setErrorMessage(errorText(err));
        } finally {
            setIsSaving(false);
        }
    };

    if (mode === "rename") {
        return (
            <li className = "px-4 py-3">
                <form onSubmit = {submitRename} className = "flex flex-col gap-1">
                    <div className = "flex items-center gap-2">
                        <Input
                            autoFocus
                            value = {draftName}
                            disabled = {isSaving}
                            aria-invalid = {!!errorMessage}
                            onChange = {e => { setDraftName(e.target.value); setErrorMessage(undefined); }}
                            onKeyDown = {e => e.key === "Escape" && !isSaving && changeMode("view")}
                        />
                        <Button type = "submit" size = "icon" aria-label = "Save name" disabled = {!draftName.trim() || isSaving}>
                            <Check />
                        </Button>
                        <Button type = "button" size = "icon" variant = "ghost" aria-label = "Cancel rename" disabled = {isSaving} onClick = {() => changeMode("view")}>
                            <X />
                        </Button>
                    </div>
                    <FieldError error = {{ message: errorMessage }} />
                </form>
            </li>
        );
    }

    if (mode === "confirmDelete") {
        return (
            <li className = "flex flex-col gap-1 bg-destructive/5 px-4 py-3">
                <div className = "flex items-center justify-between gap-2">
                    <span className = "text-sm">
                        Delete <strong>{tag.name}</strong>? It will be removed from all of your recipes.
                    </span>
                    <div className = "flex shrink-0 gap-2">
                        <Button size = "sm" variant = "destructive" disabled = {isSaving} onClick = {confirmDelete}>
                            Delete
                        </Button>
                        <Button size = "sm" variant = "ghost" disabled = {isSaving} onClick = {() => changeMode("view")}>
                            Cancel
                        </Button>
                    </div>
                </div>
                <FieldError error = {{ message: errorMessage }} />
            </li>
        );
    }

    return (
        <li className = "group flex items-center justify-between gap-2 px-4 py-3 hover:bg-muted/50">
            <div className = "flex min-w-0 items-center gap-2">
                <TagIcon className = "size-4 shrink-0 text-muted-foreground" />
                <span className = "truncate font-medium">{tag.name}</span>
            </div>

            <div className = "flex shrink-0 items-center gap-1">
                {/* Reuses the tag filter the recipe list already reads from the URL */}
                <Button variant = "link" size = "sm" nativeButton = {false} render = {<Link to = {`/?tag=${tag.id}`} />}>
                    View recipes
                </Button>
                <Button size = "icon-sm" variant = "ghost" aria-label = {`Rename ${tag.name}`} onClick = {startRename}>
                    <Pencil />
                </Button>
                <Button size = "icon-sm" variant = "ghost" aria-label = {`Delete ${tag.name}`} onClick = {() => changeMode("confirmDelete")}>
                    <Trash2 className = "text-destructive" />
                </Button>
            </div>
        </li>
    );
}
