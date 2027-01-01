export default function FormField({
  label,
  name,
  required = false,
  children,
  ...props
}) {
  const fieldStyles =
    "mt-2 w-full rounded-lg border border-slate-300 bg-white px-4 py-2.5 text-sm outline-none transition focus:border-blue-600 focus:ring-2 focus:ring-blue-100";

  return (
    <label className="block">
      <span className="text-sm font-medium text-slate-700">
        {label}

        {required && <span className="ml-1 text-red-500">*</span>}
      </span>

      {children ? (
        <select
          name={name}
          required={required}
          className={fieldStyles}
          {...props}
        >
          {children}
        </select>
      ) : (
        <input
          name={name}
          required={required}
          className={fieldStyles}
          {...props}
        />
      )}
    </label>
  );
}
