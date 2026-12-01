import { useForm } from "react-hook-form";
import { Card, CardAction, CardContent, CardFooter, CardHeader, CardTitle } from "./ui/card";
import { Button } from "./ui/button";
import type { CreateUserRequest } from "@/domain/domain";
import { createUser } from "@/lib/api";
import { useNavigate } from "react-router";
import { applyApiError } from "@/lib/apiFetch";

// class for styling inputs
const inputClass = "w-full h-12 px-3 text-lg border rounded-md";

export default function CreateUserForm() {
    const {register, handleSubmit, setError, formState: {errors, isValid}} = useForm<CreateUserRequest>();
    const navigate = useNavigate();

    const onSubmit = async (data) => {
        console.log(data);

        if (!isValid) {
            console.log(isValid);
            console.log(errors);
            throw new Error("Invalid data");
        }

        // Create the request from the form data, and send to the api.
        // If it fails here, an error will be set in errors.root.message .
        // Root is chosen as the name just to signify that it came from the backend, not client side.
        try {
            const request: CreateUserRequest = {
                username: data.username,
                email: data.email,
                password: data.password,
                passwordConfirm: data.passwordConfirm,
            };

            await createUser(request);
            navigate("/login")
        } catch (error) {
            console.error(error);
            applyApiError(error, setError); // Uses the helper function to apply errors from the api into the formState 
            // setError("root", {message: "Couldn't create account."})
        }
    }

    return (
        <form className = "flex justify-center px-4" onSubmit = {handleSubmit(onSubmit)}>
            <Card className = "w-full max-w-sm">
                <CardHeader className = "justify-center">
                    <CardTitle>Register</CardTitle>
                </CardHeader>
                <CardContent>
                    <div className = "flex flex-col items-center gap-5">
                        <input className = {inputClass} type = "text" placeholder = "Username" {...register("username", {
                                required: "Username is required",
                                maxLength: {value: 25, message: "Username cannot exceed 25 characters"},
                            })}>
                        </input>

                        <input className = {inputClass} type = "email" placeholder = "Email" {...register("email", {
                                required: "Email is required",
                                maxLength: {value: 75, message: "Email cannot exceed 75 characters",
                            }})}>
                        </input>

                        <input className = {inputClass} type = "password" placeholder = "Password" {...register("password", {
                                required: "Password is required",
                                minLength: {value: 8, message: "Password must be at least 8 characters"},
                                maxLength: {value: 20, message: "Password cannot exceed 20 characters"},
                            })}>                           
                        </input>

                        <input className = {inputClass} type = "password" placeholder = "Confirm Password" {...register("passwordConfirm", {
                            required: "Confirm password is required is required",
                            validate: (passwordConfirm, {password}) => {if (password !== passwordConfirm) return "Passwords do not match"}
                            })}>
                        </input>

                        {/* Displays any errors */}
                        {Object.entries(errors).map(([name, error]) => (
                            <p key={name} className="text-sm text-red-500">
                                {error?.message as string}
                            </p>
                        ))}
                    </div>
                </CardContent>
                <CardFooter className = "flex justify-center">
                    <Button className = "w-1/2 text-lg" type = "submit">
                        Register
                    </Button>
                </CardFooter>
            </Card>
        </form>
    );
}