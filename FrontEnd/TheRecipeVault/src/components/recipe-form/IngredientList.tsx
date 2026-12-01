import { Controller, useFieldArray, useFormContext } from "react-hook-form";
import AsyncCreatableSelect from "react-select/async-creatable";
import type { Ingredient } from "@/domain/domain";
import { getIngredients } from "@/lib/api";
import { Button } from "@/components/ui/button";
import { FieldError } from "@/components/ui/FormField";
import { Input } from "@/components/ui/input";
import type { RecipeFormValues } from "./recipeFormValues";

type IngredientOption = { label: string };

// Ingredients are still sent by name: the backend finds or creates each one
const loadIngredients = async (input: string): Promise<IngredientOption[]> => {
    if (!input.trim()) return [];
    const res = await getIngredients(input);
    return (res.content as Ingredient[]).map(i => ({ label: i.name }));
};

export function IngredientList() {
    const { control } = useFormContext<RecipeFormValues>();
    const { fields, append, remove } = useFieldArray({ control, name: "recipeIngredients" });

    return (
        <section className="flex w-full flex-col gap-2">
            <h2 className="text-lg font-medium">Ingredients</h2>
            {fields.map((field, i) => (
                <IngredientRow key={field.id} index={i} onRemove={() => remove(i)} />
            ))}
            <Button variant="ghost" className="self-center" type="button" onClick={() => append({ name: "", quantity: 0, unit: "" })}>
                Add ingredient
            </Button>
        </section>
    );
}

function IngredientRow({ index, onRemove }: { index: number; onRemove: () => void }) {
    const { register, control, formState: { errors } } = useFormContext<RecipeFormValues>();

    return (
        <div className="flex flex-col gap-1">
            {/* Phones: ingredient name on its own row, qty/unit/delete beneath it. sm: and up: one row */}
            <div className="flex w-full flex-wrap items-center gap-2 sm:flex-nowrap">
                <Input className="min-w-0 flex-1 sm:w-24 sm:flex-none" type="number" step="any" placeholder="Qty" {...register(`recipeIngredients.${index}.quantity`, { valueAsNumber: true })} />
                <Input className="min-w-0 flex-1 sm:w-28 sm:flex-none" placeholder="Unit" {...register(`recipeIngredients.${index}.unit`)} />
                <Controller
                    control={control}
                    name={`recipeIngredients.${index}.name`}
                    rules={{ required: "Choose or create an ingredient" }}
                    render={({ field }) => (
                        <AsyncCreatableSelect<IngredientOption, false>
                            className="order-first min-w-0 basis-full sm:order-none sm:basis-auto sm:flex-1"
                            instanceId={`ingredient-${index}`}
                            cacheOptions
                            loadOptions={loadIngredients}
                            placeholder="Search or create..."
                            formatCreateLabel={input => `Create "${input}"`}
                            value={field.value ? { label: field.value } : null}
                            onChange={opt => field.onChange(opt?.label ?? "")}
                            onBlur={field.onBlur}
                        />
                    )}
                />
                <Button variant="destructive" type="button" onClick={onRemove}>Delete</Button>
            </div>
            <FieldError error={errors.recipeIngredients?.[index]?.name} />
        </div>
    );
}
