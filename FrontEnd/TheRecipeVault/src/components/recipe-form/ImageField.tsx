import { useEffect, useState } from "react";
import { useFormContext, useWatch } from "react-hook-form";
import { FormField } from "@/components/ui/FormField";
import { Input } from "@/components/ui/input";
import { useImage } from "@/hooks/useImage";
import type { RecipeFormValues } from "./recipeFormValues";

// Image file picker. When editing, leaving it empty keeps the recipe's current image
export function ImageField({ hasExistingImage }: { hasExistingImage: boolean }) {
    const { register } = useFormContext<RecipeFormValues>();

    return (
        <FormField label={hasExistingImage ? "Replace image" : "Image"} htmlFor="image">
            <Input id="image" type="file" accept="image/jpeg,image/png,image/webp,image/gif" {...register("image")} />
        </FormField>
    );
}

// Shows the newly picked image, or the recipe's current one when nothing new is picked
// The existing image is fetched through useImage, since it needs the auth header and the backend's host
export function ImagePreview({ existingImagePath }: { existingImagePath?: string }) {
    const { control } = useFormContext<RecipeFormValues>();
    const files = useWatch({ control, name: "image" });
    const { src: existingSrc } = useImage(existingImagePath);
    const previewUrl = useObjectUrl(files?.[0]) ?? existingSrc;

    if (!previewUrl) {
        return (
            <div className="flex h-full min-h-48 items-center justify-center rounded-lg border border-dashed text-sm text-muted-foreground">
                No image selected
            </div>
        );
    }

    return <img className="h-full max-h-96 w-full rounded-lg object-contain" src={previewUrl} alt="Recipe" />;
}

// Creates a temporary URL for a local file and frees it when the file changes or the component unmounts
function useObjectUrl(file?: File) {
    const [preview, setPreview] = useState<{ file: File; url: string }>();

    useEffect(() => {
        if (!file) return;
        const url = URL.createObjectURL(file);
        // Syncing with the browser's object URL store is what effects are for, so setState here is intended
        // eslint-disable-next-line react-hooks/set-state-in-effect
        setPreview({ file, url });
        return () => URL.revokeObjectURL(url);
    }, [file]);

    // Ignore a leftover preview from a previous (or removed) file
    return preview && preview.file === file ? preview.url : undefined;
}
