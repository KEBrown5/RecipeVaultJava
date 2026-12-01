import { useFieldArray, useFormContext } from "react-hook-form";
import { Button } from "@/components/ui/button";
import { FieldError } from "@/components/ui/FormField";
import { Input } from "@/components/ui/input";
import { Textarea } from "@/components/ui/textarea";
import type { RecipeFormValues } from "./recipeFormValues";

export function StepList() {
    const { control } = useFormContext<RecipeFormValues>();
    const { fields, append, remove } = useFieldArray({ control, name: "steps" });

    return (
        <section className="flex w-full flex-col gap-2">
            <h2 className="text-lg font-medium">Steps</h2>
            {fields.map((field, i) => (
                <StepRow key={field.id} index={i} onRemove={() => remove(i)} />
            ))}
            <Button variant="ghost" className="self-center" type="button" onClick={() => append({ name: "", description: "" })}>
                Add step
            </Button>
        </section>
    );
}

function StepRow({ index, onRemove }: { index: number; onRemove: () => void }) {
    const { register, formState: { errors } } = useFormContext<RecipeFormValues>();
    const stepErrors = errors.steps?.[index];

    return (
        <div className="flex flex-col gap-1">
            {/* Phones: number, title and delete on one row, instructions beneath. sm: and up: one row */}
            <div className="flex w-full flex-wrap items-start gap-2 sm:flex-nowrap">
                <span className="mt-1.5 w-6 shrink-0 text-right text-sm text-muted-foreground">{index + 1}.</span>
                <Input className="min-w-0 flex-1 sm:w-48 sm:flex-none" placeholder="Step title" {...register(`steps.${index}.name`, { required: "Step title is required" })} />
                <Textarea className="order-last min-h-8 basis-full resize-none sm:order-none sm:basis-auto sm:flex-1" rows={1} placeholder="Instructions" {...register(`steps.${index}.description`, { required: "Instructions are required" })} />
                <Button variant="destructive" type="button" onClick={onRemove}>Delete</Button>
            </div>
            <FieldError error={stepErrors?.name} />
            <FieldError error={stepErrors?.description} />
        </div>
    );
}
