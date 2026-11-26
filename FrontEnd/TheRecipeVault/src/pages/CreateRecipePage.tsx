// Will be used for both creating a recipe and editing it
// Maybe pass info into it and check if its null? If its null then
// we're creating a new recipe, and if not then auto-populate the fields with it

import { Card, CardContent } from "@/components/ui/card";
import type { CreateRecipeRequest, Ingredient, Step, Tag } from "@/domain/domain";
import { PublicityStatusEnum, RecipeStatus } from "@/domain/domain";
import { useCreateRecipe } from "@/hooks/useRecipes";
import { useCreateTag, useTags } from "@/hooks/useTags";
import { getIngredients } from "@/lib/api";
import { applyApiError } from "@/lib/apiFetch";
import { useEffect, useState } from "react";
import { useNavigate } from "react-router";
import { Controller, useFieldArray, useForm, type SubmitHandler } from "react-hook-form";
import AsyncCreatableSelect from "react-select/async-creatable";
import CreatableSelect from "react-select/creatable";

type TagOption = { label: string; value: string };
const toTagOption = (tag: Tag): TagOption => ({ label: tag.name, value: tag.id });

// What the form holds: the request fields (imageUrl is set by the backend),
// plus the selected image file
type CreateRecipeFormValues = Omit<CreateRecipeRequest, "imageUrl"> & {
    image?: FileList;
};

type IngredientOption = { label: string; }

const CreateRecipePage: React.FC = () => {
    const {register, handleSubmit, control, setError, setValue, watch, formState: {errors, isSubmitting}} = useForm<CreateRecipeFormValues>({defaultValues:{steps: [{ name: "", description: "" }], recipeIngredients: [{ name: "", quantity: 0, unit: "" }], tags: [], publicity: PublicityStatusEnum.PRIVATE}})
    const createRecipeMutation = useCreateRecipe();
    const navigate = useNavigate();

    const imageFiles = watch("image");
    const [imagePreview, setImagePreview] = useState<string | null>(null);

    useEffect(() => {
        const file = imageFiles?.[0];
        if (!file) {
            setImagePreview(null);
            return;
        }
        const url = URL.createObjectURL(file);
        setImagePreview(url);
        return () => URL.revokeObjectURL(url);   // frees the preview's memory when the file changes or the page closes
    }, [imageFiles]);

    // Fetch existing tags that the user has created and prepopulate the field
    const {isPending: tagsLoading, isError: tagsError, data} = useTags();
    const createTagMutation = useCreateTag();
    const tags: Tag[] = data?.content ?? [];
    const tagOptions: TagOption[] = tags.map(toTagOption);

    const {fields: stepFields, append: appendStep, remove: removeStep} = useFieldArray({
        control,
        name: "steps",
    });

    const {fields: ingredientFields, append: appendIngredient, remove: removeIngredient} = useFieldArray({
        control, 
        name: "recipeIngredients",
    });

    const loadIngredients = async (input: string): Promise<IngredientOption[]> => {
        if (!input.trim()) return [];

        const res = await getIngredients(input);
        const data: Ingredient[] = res.content;

        return data.map(i => ({ label: i.name, value: i.name, id: i.id }));
    };

    // Sends the recipe and the selected image (if any) to the api in one request.
    // The status comes from whichever submit button was clicked (its value attribute);
    // pressing Enter in a field counts as clicking the first button (Upload)
    const onSubmit: SubmitHandler<CreateRecipeFormValues> = async (data, event) => {
        const submitter = (event?.nativeEvent as SubmitEvent | undefined)?.submitter as HTMLButtonElement | null | undefined;
        const status = submitter?.value === RecipeStatus.DRAFT ? RecipeStatus.DRAFT : RecipeStatus.PUBLISHED;

        const { image, ...rest } = data;   // keep the FileList out of the JSON
        const recipe = { ...rest, status };

        try {
            await createRecipeMutation.mutateAsync({ recipe, image: image?.[0] });
            navigate("/");
        } catch (error) {
            console.error(error);
            applyApiError(error, setError);
        }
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
                            <Controller
                                control={control}
                                name="tags"
                                render={({ field }) => (
                                    <CreatableSelect<TagOption, true>
                                        instanceId="tags"
                                        isMulti
                                        options={tagOptions}
                                        isLoading={tagsLoading || createTagMutation.isPending}
                                        isDisabled={createTagMutation.isPending}
                                        placeholder={tagsError ? "Couldn't load tags" : "Select or create tags..."}
                                        formatCreateLabel={input => `Create "${input}"`}
                                        value={(field.value ?? []).map(toTagOption)}
                                        onChange={opts => field.onChange(opts.map(o => ({ id: o.value, name: o.label })))}
                                        onCreateOption={async input => {
                                            try {
                                                const created: Tag = await createTagMutation.mutateAsync({ name: input.trim() });
                                                field.onChange([...(field.value ?? []), created]);
                                            } catch {
                                                setError("tags", { message: "Couldn't create tag" });
                                            }
                                        }}
                                        onBlur={field.onBlur}
                                    />
                                )}
                            />
                            {errors.tags?.message}
                        </div>

                        {/* Image */}
                        <div>
                            <label>Image</label>
                            <input type = "file" accept = "image/jpeg,image/png,image/webp,image/gif" {...register("image")}></input>
                            {imagePreview && (
                                <img src = {imagePreview} alt = "Selected recipe image"></img>
                            )}
                        </div>

                        {/* Servings */}
                        <div>
                            <label>Servings</label>
                            <input type = "number" placeholder = "servings" {...register("servings")}></input>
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
                                            value={field.value ? {label: field.value} : null}
                                            onChange={opt => {
                                                field.onChange(opt?.label ?? "");
                                            }}
                                            onBlur={field.onBlur}
                                            />
                                        )}
                                    />
                                    {errors.recipeIngredients?.[i]?.name?.message}

                                    <input
                                        type="number"
                                        step="any"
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

                        {/* Errors from the backend (validation, image too large, etc.) */}
                        {errors.root?.message && <p className = "text-sm text-red-500">{errors.root.message}</p>}

                        <div>
                            <button type = "submit" value = {RecipeStatus.PUBLISHED} className = "mx-5" disabled = {isSubmitting}>Upload</button>
                            <button type = "submit" value = {RecipeStatus.DRAFT} disabled = {isSubmitting}>Save as draft</button>
                        </div>
                    </CardContent>
                </Card>
            </form>
        </div>
    );
}

export default CreateRecipePage;