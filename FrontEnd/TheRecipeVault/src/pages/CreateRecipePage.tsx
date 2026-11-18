// Will be used for both creating a recipe and editing it
// Maybe pass info into it and check if its null? If its null then
// we're creating a new recipe, and if not then auto-populate the fields with it

import { Card, CardContent } from "@/components/ui/card";
import type { CreateRecipeRequest, Ingredient, Step } from "@/domain/domain";
import { getIngredients } from "@/lib/api";
import { Controller, useFieldArray, useForm, type SubmitHandler } from "react-hook-form";
import AsyncCreatableSelect from "react-select/async-creatable";

const CreateRecipePage: React.FC = () => {
    const {register, handleSubmit, control, setError, setValue, formState: {errors}} = useForm<CreateRecipeRequest>({defaultValues:{steps: [], recipeIngredients: []}})

    const {fields: stepFields, append: appendStep, remove: removeStep} = useFieldArray({
        control,
        name: "steps",
    });

    const {fields: ingredientFields, append: appendIngredient, remove: removeIngredient} = useFieldArray({
        control, 
        name: "recipeIngredients",
    });

    // type IngredientOption = { label: string; value: string; id?: Ingredient["id"] };
    type IngredientOption = { label: string; }

    const loadIngredients = async (input: string): Promise<IngredientOption[]> => {
        if (!input.trim()) return [];

        const res = await getIngredients(input);
        const data: Ingredient[] = res.content;

        return data.map(i => ({ label: i.name, value: i.name, id: i.id }));
    };

    // Pass this to the api once form is finished
    const onSubmit: SubmitHandler<CreateRecipeRequest> = (data) => {
        console.log(data);
        setError("root", {message: "Invalid"});
    }

    return (
        <div className = "w-full h-full">
            <form className = "justify-center" onSubmit = {handleSubmit(onSubmit)}>
                <Card>
                    <CardContent className = "flex flex-col items-center gap-4">
                        {/* Title */}
                        <div className = "flex flex-col max-w-md">
                            <label>Title</label>
                            <input type = "text" placeholder = "title" {...register("title", {required: "Title is required"})}></input>
                            {errors.title?.message}
                        </div>
                        
                        {/* Content/description */}
                        <div className = "flex flex-col">
                            <label>Description</label>
                            <input type = "text" placeholder = "description" {...register("description")}></input>
                            {errors.description?.message}
                        </div>

                        {/* Tags */}
                        <div>
                            <label>Tags</label>
                           
                        </div>

                        {/* Image */}
                        <div>

                        </div>

                        {/* Servings */}
                        <div>

                        </div>

                        {/* Prep/Cook Time */}
                        <div>
                            <label>PrepTime</label>
                            <input type = "number" placeholder = "prepTime" {...register("prepTime")}></input>
                        </div>

                        <div>
                            <label>CookTime</label>
                            <input type = "number" placeholder = "cookTime" {...register("cookTime")}></input>
                        </div>

                        {/* Ingredients */}
                        <div>
                            <div className = "flex flex-col my-3" id = "ingredientContainer">
                                {ingredientFields.map((field, i) => (
                                <div key={field.id}>
                                    <Controller
                                        control={control}
                                        name={`recipeIngredients.${i}.name`}
                                        rules={{ required: "Choose or create an ingredient" }}
                                        render={({ field }) => (
                                            <AsyncCreatableSelect<IngredientOption, false>
                                            instanceId={`ingredient-${i}`}
                                            cacheOptions
                                            loadOptions={loadIngredients}
                                            placeholder="Search or create..."
                                            formatCreateLabel={input => `Create "${input}"`}
                                            //value={field.value ? { label: field.value, value: field.value } : null}
                                            value={field.value ? {label: field.value} : null}
                                            onChange={opt => {
                                                field.onChange(opt?.label ?? "");
                                                // setValue(`recipeIngredients.${i}.ingredientId`, opt?.id);
                                            }}
                                            onBlur={field.onBlur}
                                            />
                                        )}
                                    />
                                    {errors.recipeIngredients?.[i]?.name?.message}

                                    <input
                                        type="number"
                                        placeholder="Quantity"
                                        {...register(`recipeIngredients.${i}.quantity`, { valueAsNumber: true })}
                                    />
                                    <input
                                        type="text"
                                        placeholder="Unit"
                                        {...register(`recipeIngredients.${i}.unit`)}
                                    />

                                    <button type="button" onClick={() => removeIngredient(i)}>Delete</button>
                                </div>
                                ))}

                                <button
                                    type="button"
                                    onClick={() => appendIngredient({ name: "", quantity: 0, unit: "" })}
                                    >
                                    Add Ingredient
                                </button>
                            </div>
                        </div>

                        {/* Steps */}
                        <div>
                            <div className = "flex flex-col my-3" id = "stepContainer">
                                {stepFields.map((field, i) => (
                                    <div key={field.id}>
                                        <input
                                            placeholder="Step title"
                                            type="text"
                                            {...register(`steps.${i}.name`, { required: "Step title is required" })}
                                        />
                                        {errors.steps?.[i]?.name?.message}

                                        <input
                                            placeholder="Instructions"
                                            type="text"
                                            {...register(`steps.${i}.description`, { required: "Instructions are required" })}
                                        />
                                        {errors.steps?.[i]?.description?.message}

                                        <button type="button" onClick={() => removeStep(i)}>Delete</button>
                                    </div>
                                ))}
                            </div>
                            <button type="button" onClick={() => appendStep({ name: "", description: "" })}>Add Step</button>
                        </div>

                        <button type = "submit" className = "mx-5">Upload</button>
                        <button>Save as draft</button>
                    </CardContent>
                </Card>
            </form>
        </div>
    );
}

export default CreateRecipePage;