import { FormProvider, useForm, type SubmitHandler } from "react-hook-form";
import { RecipeStatus } from "@/domain/domain";
import { applyApiError } from "@/lib/apiFetch";
import { Button } from "@/components/ui/button";
import { Card, CardContent } from "@/components/ui/card";
import { BasicInfoFields } from "./BasicInfoFields";
import { ImageField, ImagePreview } from "./ImageField";
import { IngredientList } from "./IngredientList";
import { StepList } from "./StepList";
import { TagSelect } from "./TagSelect";
import type { RecipeFormValues } from "./recipeFormValues";

interface RecipeFormProps {
    defaultValues: RecipeFormValues;
    existingImagePath?: string;   // backend path of the current image, e.g. /api/v1/images/abc.png
    publishLabel?: string;
    // Should throw on failure; the error is shown on the form
    onSubmit: (values: RecipeFormValues, status: RecipeStatus) => Promise<void>;
}

// The recipe form used for both creating and editing. It only knows about form state;
// the page decides what happens with the values
export default function RecipeForm({ defaultValues, existingImagePath, publishLabel = "Publish", onSubmit }: RecipeFormProps) {
    const form = useForm<RecipeFormValues>({ defaultValues });
    const { handleSubmit, setError, formState: { errors, isSubmitting } } = form;

    // The status comes from whichever submit button was clicked (its value attribute);
    // pressing Enter in a field counts as clicking the first button (Publish)
    const submit: SubmitHandler<RecipeFormValues> = async (values, event) => {
        const submitter = (event?.nativeEvent as SubmitEvent | undefined)?.submitter as HTMLButtonElement | null | undefined;
        const status = submitter?.value === RecipeStatus.DRAFT ? RecipeStatus.DRAFT : RecipeStatus.PUBLISHED;
        try {
            await onSubmit(values, status);
        } catch (error) {
            console.error(error);
            applyApiError(error, setError);
        }
    };

    return (
        <FormProvider {...form}>
            <form className="mx-auto w-full max-w-4xl px-3 lg:px-0" onSubmit={handleSubmit(submit)}>
                <Card>
                    <CardContent className="flex flex-col gap-6">
                        <div className="grid gap-6 md:grid-cols-2">
                            <div className="flex flex-col gap-4">
                                <BasicInfoFields />
                                <TagSelect />
                                <ImageField hasExistingImage={!!existingImagePath} />
                            </div>
                            <ImagePreview existingImagePath={existingImagePath} />
                        </div>

                        <hr />
                        <IngredientList />
                        <hr />
                        <StepList />
                        <hr />

                        {/* Errors from the backend (validation, image too large, etc.) */}
                        {errors.root?.message && <p className="text-sm text-destructive">{errors.root.message}</p>}

                        <div className="flex justify-center gap-3">
                            <Button type="submit" value={RecipeStatus.PUBLISHED} disabled={isSubmitting}>{publishLabel}</Button>
                            <Button type="submit" variant="outline" value={RecipeStatus.DRAFT} disabled={isSubmitting}>Save as draft</Button>
                        </div>
                    </CardContent>
                </Card>
            </form>
        </FormProvider>
    );
}
