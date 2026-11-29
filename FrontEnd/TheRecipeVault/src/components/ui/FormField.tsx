import type { ReactNode } from "react";
import { cn } from "@/lib/utils";
import { Label } from "./label";

interface FormFieldProps {
    label: string;
    htmlFor?: string;
    error?: { message?: string };   // accepts react-hook-form's FieldError
    className?: string;
    children: ReactNode;
}

// A label, the input passed as children, and its validation message.
// Change the look of every form field here instead of in each form
export function FormField({ label, htmlFor, error, className, children }: FormFieldProps) {
    return (
        <div className={cn("flex w-full flex-col gap-1.5", className)}>
            <Label htmlFor={htmlFor} className="text-base">{label}</Label>
            {children}
            <FieldError error={error} />
        </div>
    );
}

export function FieldError({ error }: { error?: { message?: string } }) {
    if (!error?.message) return null;
    return <p className="text-sm text-destructive">{error.message}</p>;
}
