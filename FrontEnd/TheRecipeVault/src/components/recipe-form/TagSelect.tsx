import { useController, useFormContext } from "react-hook-form";
import CreatableSelect from "react-select/creatable";
import { FormField } from "@/components/ui/FormField";
import { useCreateTag, useTags } from "@/hooks/useTags";
import type { RecipeFormValues } from "./recipeFormValues";

type TagOption = { label: string; value: string };   // value is the tag's id

// Multi-select of the user's tags. Creating a new tag calls POST /tags right away,
// so the form only ever holds IDs of tags that already exist
export function TagSelect() {
    const { control, setError, clearErrors } = useFormContext<RecipeFormValues>();
    const { field, fieldState } = useController({ control, name: "tagIds" });

    const { data, isPending, isError } = useTags();
    const createTag = useCreateTag();

    const options: TagOption[] = (data?.content ?? []).map(tag => ({ label: tag.name, value: tag.id }));
    const selectedIds = field.value ?? [];
    // An id missing from options shouldn't happen, but keep it visible rather than drop it silently
    const selected = selectedIds.map(id => options.find(o => o.value === id) ?? { label: "Unknown tag", value: id });

    const handleCreate = async (input: string) => {
        try {
            const created = await createTag.mutateAsync({ name: input.trim() });
            clearErrors("tagIds");
            field.onChange([...selectedIds, created.id]);
        } catch {
            setError("tagIds", { message: `Couldn't create tag "${input.trim()}"` });
        }
    };

    return (
        <FormField label="Tags" error={fieldState.error}>
            <CreatableSelect<TagOption, true>
                instanceId="tags"
                isMulti
                options={options}
                value={selected}
                onChange={opts => field.onChange(opts.map(o => o.value))}
                onCreateOption={handleCreate}
                onBlur={field.onBlur}
                isLoading={isPending || createTag.isPending}
                isDisabled={createTag.isPending}
                placeholder={isError ? "Couldn't load tags" : "Select or create tags..."}
                formatCreateLabel={input => `Create "${input}"`}
            />
        </FormField>
    );
}
