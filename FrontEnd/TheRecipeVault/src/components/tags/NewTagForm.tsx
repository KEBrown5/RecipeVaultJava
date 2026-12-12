import { useState, type FormEvent } from "react";
import { Plus } from "lucide-react";
import { Button } from "@/components/ui/button";
import { Input } from "@/components/ui/input";
import { FieldError } from "@/components/ui/FormField";
import { useCreateTag } from "@/hooks/useTags";

interface NewTagFormProps {
    existingNames: string[]; // used to reject duplicates before calling the backend
}

// Inline create form: an input and an Add button. Clears itself after a tag is created
export function NewTagForm({ existingNames }: NewTagFormProps) {
    const [name, setName] = useState("");
    const [errorMessage, setErrorMessage] = useState<string>();
    const createTag = useCreateTag();

    const handleSubmit = async (e: FormEvent) => {
        e.preventDefault();
        const trimmed = name.trim();
        if (!trimmed) return;

        if (existingNames.some(n => n.toLowerCase() === trimmed.toLowerCase())) {
            setErrorMessage(`You already have a tag called "${trimmed}"`);
            return;
        }

        try {
            await createTag.mutateAsync({ name: trimmed });
            setName("");
            setErrorMessage(undefined);
        } catch {
            setErrorMessage(`Couldn't create tag "${trimmed}"`);
        }
    };

    return (
        <form onSubmit = {handleSubmit} className = "flex flex-col gap-1 sm:w-72">
            <div className = "flex gap-2">
                <Input
                    placeholder = "New tag name"
                    value = {name}
                    onChange = {e => setName(e.target.value)}
                    aria-invalid = {!!errorMessage}
                />
                <Button type = "submit" disabled = {!name.trim() || createTag.isPending}>
                    <Plus /> Add
                </Button>
            </div>
            <FieldError error = {{ message: errorMessage }} />
        </form>
    );
}
