import { Controller, useFormContext } from "react-hook-form";
import { PublicityStatusEnum } from "@/domain/domain";
import { FormField } from "@/components/ui/FormField";
import { Input } from "@/components/ui/input";
import { Label } from "@/components/ui/label";
import { RadioGroup, RadioGroupItem } from "@/components/ui/radio-group";
import { Textarea } from "@/components/ui/textarea";
import type { RecipeFormValues } from "./recipeFormValues";

// Title, description, publicity, servings and times
export function BasicInfoFields() {
    const { register, control, formState: { errors } } = useFormContext<RecipeFormValues>();

    return (
        <>
            <FormField label="Title" htmlFor="title" error={errors.title}>
                <Input id="title" placeholder="Grandma's lasagna" {...register("title", { required: "Title is required" })} />
            </FormField>

            <FormField label="Description" htmlFor="description" error={errors.description}>
                <Textarea id="description" className="min-h-32" placeholder="What makes this recipe special?" {...register("description")} />
            </FormField>

            <div className="grid w-full grid-cols-1 gap-3 sm:grid-cols-3">
                <FormField label="Servings" htmlFor="servings" error={errors.servings}>
                    <Input id="servings" type="number" min={1} {...register("servings", { valueAsNumber: true })} />
                </FormField>
                <FormField label="Prep (min)" htmlFor="prepTime" error={errors.prepTime}>
                    <Input id="prepTime" type="number" min={0} {...register("prepTime", { valueAsNumber: true })} />
                </FormField>
                <FormField label="Cook (min)" htmlFor="cookTime" error={errors.cookTime}>
                    <Input id="cookTime" type="number" min={0} {...register("cookTime", { valueAsNumber: true })} />
                </FormField>
            </div>

            <FormField label="Visibility">
                <Controller
                    control={control}
                    name="publicity"
                    render={({ field }) => (
                        <RadioGroup value={field.value} onValueChange={value => field.onChange(value as PublicityStatusEnum)} onBlur={field.onBlur}>
                            <div className="flex items-center gap-3">
                                <RadioGroupItem value={PublicityStatusEnum.PRIVATE} id="private" />
                                <Label htmlFor="private">Private</Label>
                            </div>
                            <div className="flex items-center gap-3">
                                <RadioGroupItem value={PublicityStatusEnum.PUBLIC} id="public" />
                                <Label htmlFor="public">Public</Label>
                            </div>
                        </RadioGroup>
                    )}
                />
                <p className="text-sm text-muted-foreground">Drafts are always saved as private.</p>
            </FormField>
        </>
    );
}
