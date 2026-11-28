import type { UserLoginRequest } from "@/domain/domain";
import { useForm } from "react-hook-form";
import { useNavigate } from "react-router";
import { Card, CardContent, CardDescription, CardFooter, CardHeader, CardTitle } from "./ui/card";
import { Button } from "./ui/button";
import { applyApiError } from "@/lib/apiFetch";
import { useAuth } from "@/hooks/AuthContext";

// class for styling inputs
const inputClass = "w-full h-12 px-3 text-lg border rounded-md";

export default function LoginForm() {
    const {register, handleSubmit, setError, formState: {errors, isValid}} = useForm<UserLoginRequest>();
    const {login} = useAuth();
    const navigate = useNavigate();

    // Create the request from the form data, and send to the api.
    // If it fails here, an error will be set in errors.root.message .
    // Root is chosen as the name just to signify that it came from the backend, not client side.

    const onSubmit = async (data) => {
        console.log(data);

        if (!isValid) {
            throw new Error("Invalid login request");
        }

        try {
            const request: UserLoginRequest = {
                email: data.email,
                password: data.password,
            }

            await login(request);
            navigate("/");
        } catch (error) {
            console.error(error);
            applyApiError(error, setError); // Uses the helper function to apply errors from the api into the formState 
        }
    }

    return (
        <form className = "flex justify-center" onSubmit = {handleSubmit(onSubmit)}>
            <Card className = "w-full max-w-sm">
                <CardHeader className = "justify-center">
                    <CardTitle>Login</CardTitle>
                </CardHeader>
                <CardContent>
                    <div className = "flex flex-col items-center gap-5">
                        <input className = {inputClass} type = "email" placeholder = "Email" {...register("email", {required: "Email is required"})}></input>

                        <input className = {inputClass} type = "password" placeholder = "Password" {...register("password", {required: "Password is required"})}></input>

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
    )

}