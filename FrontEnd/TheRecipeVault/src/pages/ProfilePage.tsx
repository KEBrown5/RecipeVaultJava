import { useState } from "react";
import { useForm } from "react-hook-form";
import { useNavigate } from "react-router";
import { Avatar, AvatarFallback } from "@/components/ui/avatar";
import { Button } from "@/components/ui/button";
import { Card, CardContent, CardDescription, CardFooter, CardHeader, CardTitle } from "@/components/ui/card";
import { FormField } from "@/components/ui/FormField";
import { Input } from "@/components/ui/input";
import type { UpdatePasswordRequest, UpdateUserRequest, User } from "@/domain/domain";
import { useAuth } from "@/hooks/AuthContext";
import { deleteAccount, updatePassword, updateUser } from "@/lib/api";
import { ApiError, applyApiError } from "@/lib/apiFetch";

// Page for viewing and managing the logged in user's account
export default function ProfilePage() {
    const { user, loading } = useAuth();

    if (loading) {
        return <p>Loading...</p>;
    }

    if (!user) {
        return <p>User Not Authenticated</p>;
    }

    return (
        <div className="mx-auto flex w-full max-w-2xl flex-col gap-4 p-3 md:gap-6 md:p-5">
            <ProfileHeader user={user} />
            <AccountDetailsForm user={user} />
            <ChangePasswordForm />
            <DeleteAccountCard user={user} />
        </div>
    );
}

// Avatar, username and email at the top of the page
function ProfileHeader({ user }: { user: User }) {
    const initial = (user.username || user.email || "U").charAt(0).toUpperCase();

    return (
        <Card>
            <CardContent className="flex items-center gap-4">
                <Avatar className="size-12 shrink-0 md:size-16">
                    <AvatarFallback className="text-xl md:text-2xl">{initial}</AvatarFallback>
                </Avatar>
                <div className="flex min-w-0 flex-col">
                    <CardTitle className="text-2xl break-words md:text-3xl">{user.username}</CardTitle>
                    <CardDescription className="text-sm break-all md:text-base">{user.email}</CardDescription>
                </div>
            </CardContent>
        </Card>
    );
}

// Lets the user change their username and email
function AccountDetailsForm({ user }: { user: User }) {
    const { refreshUser, logoutUser } = useAuth();
    const navigate = useNavigate();
    const [saved, setSaved] = useState(false);

    const { register, handleSubmit, reset, setError, formState: { errors, isDirty, isSubmitting } } = useForm<UpdateUserRequest>({
        defaultValues: { username: user.username, email: user.email },
    });

    const onSubmit = async (values: UpdateUserRequest) => {
        setSaved(false);
        try {
            const request: UpdateUserRequest = {
                username: values.username,
                email: values.email,
            };

            await updateUser(request);

            // The login token is tied to the email, so changing it ends the session
            if (values.email !== user.email) {
                logoutUser();
                navigate("/login");
                return;
            }

            await refreshUser();
            reset(values); // the saved values become the new "clean" state
            setSaved(true);
        } catch (error) {
            console.error(error);
            applyApiError(error, setError);
        }
    };

    return (
        <form onSubmit={handleSubmit(onSubmit)}>
            <Card>
                <CardHeader>
                    <CardTitle className="text-xl md:text-2xl">Account details</CardTitle>
                    <CardDescription>Changing your email will sign you out so you can log in with the new one.</CardDescription>
                </CardHeader>
                <CardContent className="flex flex-col gap-4">
                    <FormField label="Username" htmlFor="username" error={errors.username}>
                        <Input id="username" {...register("username", {
                            required: "Username is required",
                            maxLength: { value: 25, message: "Username cannot exceed 25 characters" },
                        })} />
                    </FormField>

                    <FormField label="Email" htmlFor="email" error={errors.email}>
                        <Input id="email" type="email" {...register("email", {
                            required: "Email is required",
                            maxLength: { value: 75, message: "Email cannot exceed 75 characters" },
                        })} />
                    </FormField>

                    {errors.root?.message && <p className="text-sm text-destructive">{errors.root.message}</p>}
                    {saved && <p className="text-sm text-muted-foreground">Account details saved.</p>}
                </CardContent>
                <CardFooter className="flex flex-wrap justify-end gap-3">
                    <Button type="button" variant="outline" disabled={!isDirty || isSubmitting} onClick={() => reset()}>
                        Cancel
                    </Button>
                    <Button type="submit" disabled={!isDirty || isSubmitting}>Save changes</Button>
                </CardFooter>
            </Card>
        </form>
    );
}

// Lets the user set a new password
function ChangePasswordForm() {
    const [saved, setSaved] = useState(false);

    const { register, handleSubmit, reset, setError, formState: { errors, isSubmitting } } = useForm<UpdatePasswordRequest>({
        defaultValues: { password: "", confirmPassword: "" },
    });

    const onSubmit = async (values: UpdatePasswordRequest) => {
        setSaved(false);
        try {
            const request: UpdatePasswordRequest = {
                password: values.password,
                confirmPassword: values.confirmPassword,
            };

            await updatePassword(request);
            reset(); // never leave passwords sitting in the form
            setSaved(true);
        } catch (error) {
            console.error(error);
            applyApiError(error, setError);
        }
    };

    return (
        <form onSubmit={handleSubmit(onSubmit)}>
            <Card>
                <CardHeader>
                    <CardTitle className="text-xl md:text-2xl">Change password</CardTitle>
                </CardHeader>
                <CardContent className="flex flex-col gap-4">
                    <FormField label="New password" htmlFor="password" error={errors.password}>
                        <Input id="password" type="password" autoComplete="new-password" {...register("password", {
                            required: "Password is required",
                            minLength: { value: 8, message: "Password must be at least 8 characters" },
                            maxLength: { value: 20, message: "Password cannot exceed 20 characters" },
                        })} />
                    </FormField>

                    <FormField label="Confirm new password" htmlFor="confirmPassword" error={errors.confirmPassword}>
                        <Input id="confirmPassword" type="password" autoComplete="new-password" {...register("confirmPassword", {
                            required: "Please confirm your new password",
                            validate: (confirmPassword, { password }) => confirmPassword === password || "Passwords do not match",
                        })} />
                    </FormField>

                    {errors.root?.message && <p className="text-sm text-destructive">{errors.root.message}</p>}
                    {saved && <p className="text-sm text-muted-foreground">Password updated.</p>}
                </CardContent>
                <CardFooter className="flex justify-end">
                    <Button type="submit" disabled={isSubmitting}>Update password</Button>
                </CardFooter>
            </Card>
        </form>
    );
}

// Permanently deletes the account after the user types their username to confirm
function DeleteAccountCard({ user }: { user: User }) {
    const { logoutUser } = useAuth();
    const navigate = useNavigate();
    const [confirming, setConfirming] = useState(false);
    const [confirmText, setConfirmText] = useState("");
    const [deleting, setDeleting] = useState(false);
    const [error, setError] = useState<string | null>(null);

    const cancel = () => {
        setConfirming(false);
        setConfirmText("");
        setError(null);
    };

    const handleDelete = async () => {
        setDeleting(true);
        setError(null);
        try {
            await deleteAccount();

            // The token belongs to an account that no longer exists
            logoutUser();
            navigate("/login");
        } catch (err) {
            console.error(err);
            setError(err instanceof ApiError ? err.message : "Couldn't reach the server. Please try again.");
            setDeleting(false);
        }
    };

    return (
        <Card className="border-destructive">
            <CardHeader>
                <CardTitle className="text-xl md:text-2xl text-destructive">Delete account</CardTitle>
                <CardDescription>
                    This permanently deletes your account, recipes, tags and images. This can't be undone.
                </CardDescription>
            </CardHeader>

            {confirming && (
                <CardContent className="flex flex-col gap-4">
                    <FormField label={`Type "${user.username}" to confirm`} htmlFor="confirmDelete">
                        <Input id="confirmDelete" autoComplete="off" value={confirmText}
                            onChange={(e) => setConfirmText(e.target.value)} />
                    </FormField>
                    {error && <p className="text-sm text-destructive">{error}</p>}
                </CardContent>
            )}

            <CardFooter className="flex flex-wrap justify-end gap-3">
                {confirming ? (
                    <>
                        <Button type="button" variant="outline" disabled={deleting} onClick={cancel}>Cancel</Button>
                        <Button type="button" variant="destructive" disabled={deleting || confirmText !== user.username}
                            onClick={handleDelete}>
                            {deleting ? "Deleting..." : "Permanently delete account"}
                        </Button>
                    </>
                ) : (
                    <Button type="button" variant="destructive" onClick={() => setConfirming(true)}>Delete account</Button>
                )}
            </CardFooter>
        </Card>
    );
}
