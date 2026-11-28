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
import { RadioGroup, RadioGroupItem } from "@/components/ui/radio-group";
import { Button } from "@/components/ui/button";

type TagOption = { label: string; value: string };
// The form stores tag names, so the option's value is the name too
const toTagOption = (name: string): TagOption => ({ label: name, value: name });

// What the form holds: the request fields (imageUrl is set by the backend),
// plus the selected image file
type CreateRecipeFormValues = Omit<CreateRecipeRequest, "imageUrl"> & {
    image?: FileList;
};

type IngredientOption = { label: string; }

const CreateRecipePage: React.FC = () => {
    const {register, handleSubmit, control, setError, watch, formState: {errors, isSubmitting}} = useForm<CreateRecipeFormValues>({defaultValues:{steps: [{ name: "", description: "" }], recipeIngredients: [{ name: "", quantity: 0, unit: "" }], tags: [], publicity: PublicityStatusEnum.PRIVATE}})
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
    const tagOptions: TagOption[] = tags.map(tag => toTagOption(tag.name));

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
        <div className = "flex justify-center">
            <form className = "w-1/2 h-full" onSubmit = {handleSubmit(onSubmit)}>
                <Card>
                    <CardContent className = "flex flex-col items-start gap-4 [&_label]:text-3xl">
                        <div className = "flex w-full h-full justify-between">
                            <div className = "flex flex-col gap-4">                  
                                {/* Title */}
                                <div className = "flex flex-col max-w-md w-full">
                                    <label className = "">Recipe Title:</label>
                                    <input className = "shadow-sm text-lg rounded-lg px-2 border-solid border-1" type = "text" placeholder = "title" {...register("title", {required: "Title is required"})}></input>
                                    {errors.title?.message}
                                </div>
                                
                                {/* Content/description */}
                                <div className = "flex flex-col max-w-md w-full">
                                    <label>Description</label>
                                    <textarea className = "shadow-sm text-lg rounded-lg px-2 py-1 border-solid border-1 min-h-32 resize-y" rows = {5} placeholder = "description" {...register("description")}></textarea>
                                    {errors.description?.message}
                                </div>

                                {/* Publicity Status */}
                                <Controller
                                    control={control}
                                    name="publicity"
                                    render={({ field }) => (
                                        <RadioGroup
                                            value={field.value}
                                            onValueChange={value => field.onChange(value as PublicityStatusEnum)}
                                            onBlur={field.onBlur}   // optional
                                        >
                                            <div className="flex items-center gap-3">
                                                <RadioGroupItem value={PublicityStatusEnum.PRIVATE} id="private" />
                                                <label htmlFor="private">Private</label>
                                            </div>
                                            <div className="flex items-center gap-3">
                                                <RadioGroupItem value={PublicityStatusEnum.PUBLIC} id="public" />
                                                <label htmlFor="public">Public</label>
                                            </div>
                                        </RadioGroup>
                                    )}
                                />

                                {/* Tags */}
                                <div className = "flex flex-col max-w-md w-full">
                                    <label>Tags</label>
                                    <Controller
                                        control={control}
                                        name="tags"
                                        render={({ field }) => (
                                            <CreatableSelect<TagOption, true>
                                                className = "text-lg"
                                                instanceId="tags"
                                                isMulti
                                                options={tagOptions}
                                                isLoading={tagsLoading || createTagMutation.isPending}
                                                isDisabled={createTagMutation.isPending}
                                                placeholder={tagsError ? "Couldn't load tags" : "Select or create tags..."}
                                                formatCreateLabel={input => `Create "${input}"`}
                                                value={(field.value ?? []).map(toTagOption)}
                                                onChange={opts => field.onChange(opts.map(o => o.value))}
                                                onCreateOption={async input => {
                                                    try {
                                                        const created: Tag = await createTagMutation.mutateAsync({ name: input.trim() });
                                                        field.onChange([...(field.value ?? []), created.name]);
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

                                {/* Image select */}
                                <div className = "flex flex-col w-full">
                                    <label>Image</label>
                                    <input type = "file" accept = "image/jpeg,image/png,image/webp,image/gif" {...register("image")}></input>
                                </div>

                                {/* Servings */}
                                <div className = "flex flex-col max-w-md w-full">
                                    <label>Servings</label>
                                    <input className = "shadow-sm text-lg rounded-lg px-2 border-solid border-1" type = "number" placeholder = "servings" {...register("servings")}></input>
                                </div>

                                {/* Prep/Cook Time */}
                                <div className = "flex flex-col max-w-md w-full">
                                    <label>PrepTime</label>
                                    <input className = "shadow-sm text-lg rounded-lg px-2 border-solid border-1" type = "number" placeholder = "prepTime (minutes)" {...register("prepTime")}></input>
                                </div>

                                <div className = "flex flex-col max-w-md w-full">
                                    <label>CookTime</label>
                                    <input className = "shadow-sm text-lg rounded-lg px-2 border-solid border-1" type = "number" placeholder = "cookTime (minutes)" {...register("cookTime")}></input>
                                </div>
                            </div>

                            <div className = "relative flex-1 min-w-0 ml-4">
                                {imagePreview && (
                                    <img className = "absolute inset-0 w-full h-full object-contain" src = {imagePreview} alt = "Selected recipe image"></img>
                                )}
                            </div>
                        </div>
                        
                        <hr className = "w-full"></hr>

                        {/* Ingredients */}
                        <div className = "flex w-full">
                            <div className = "flex flex-col w-full my-3" id = "ingredientContainer">
                                {ingredientFields.map((field, i) => (
                                <div className = "flex w-full justify-evenly my-1" key={field.id}>
                                    <input
                                        className = "shadow-sm text-lg px-2 rounded-lg px-1 border-solid border-1"
                                        type="number"
                                        step="any"
                                        placeholder="Quantity"
                                        {...register(`recipeIngredients.${i}.quantity`, { valueAsNumber: true })}
                                    />

                                    <input
                                        className = "shadow-sm text-lg rounded-lg px-2 border-solid border-1"
                                        type="text"
                                        placeholder="Unit"
                                        {...register(`recipeIngredients.${i}.unit`)}
                                    />

                                    <Controller                        
                                        control={control}
                                        name={`recipeIngredients.${i}.name`}
                                        rules={{ required: "Choose or create an ingredient" }}
                                        render={({ field }) => (
                                            <AsyncCreatableSelect<IngredientOption, false>
                                            className="flex-1 text-lg min-w-0 shadow-sm"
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

                                    <Button variant = "destructive" className = "self-center" type="button" onClick={() => removeIngredient(i)}>Delete</Button>
                                </div>
                                ))}

                                <Button
                                    variant = "ghost"
                                    className = "text-lg w-1/4 self-center my-3"
                                    type="button"
                                    onClick={() => appendIngredient({ name: "", quantity: 0, unit: "" })}
                                    >
                                    Add Ingredient
                                </Button>
                            </div>
                        </div>

                        <hr className = "w-full"></hr>

                        {/* Steps */}
                        <div className = "flex w-full">
                            <div className = "flex flex-col w-full my-3" id = "stepContainer">
                                {stepFields.map((field, i) => (
                                    <div className = "flex w-full justify-evenly my-1" key={field.id}>
                                        <input
                                            className="rounded-lg text-lg px-2 border-solid border-1 shadow-sm"
                                            placeholder="Step title"
                                            type="text"
                                            {...register(`steps.${i}.name`, { required: "Step title is required" })}
                                        />
                                        {errors.steps?.[i]?.name?.message}

                                        <textarea
                                            className="flex-1 text-lg rounded-lg px-2 border-solid border-1 shadow-sm field-sizing-content resize-none max-h-32"
                                            rows={1}
                                            placeholder="Instructions"
                                            {...register(`steps.${i}.description`, { required: "Instructions are required" })}
                                        />
                                        {errors.steps?.[i]?.description?.message}

                                        <Button variant = "destructive" className = "self-center" type="button" onClick={() => removeStep(i)}>Delete</Button>
                                    </div>
                                ))}

                                <Button variant = "ghost" className = "text-lg w-1/4 self-center my-3" type="button" onClick={() => appendStep({ name: "", description: "" })}>Add Step</Button>
                            </div>
                        </div>

                        <hr className = "w-full"></hr>

                        {/* Errors from the backend (validation, image too large, etc.) */}
                        {errors.root?.message && <p className = "text-sm text-red-500">{errors.root.message}</p>}

                        <div className = "flex w-full justify-center">
                            {/* <button type = "submit" value = {RecipeStatus.PUBLISHED} className = "mx-5 text-lg" disabled = {isSubmitting}>Upload</button> */}
                            <Button type = "submit" value = {RecipeStatus.PUBLISHED} className = "text-lg" disabled = {isSubmitting}>Publish</Button>
                            <Button type = "submit" value = {RecipeStatus.DRAFT} className = "text-lg" disabled = {isSubmitting}>Save as draft</Button>
                        </div>
                    </CardContent>
                </Card>
            </form>
        </div>
    );
}

export default CreateRecipePage;