import type { ComponentPropsWithoutRef, FC } from 'react';

export const Button: FC<ComponentPropsWithoutRef<'button'>> = ({
  children, className, ...props
}) => (
  <button
    type="submit"
    {...props}
    className={`rounded-lg border border-zz-line bg-white px-3 py-2
      text-sm font-medium text-zz-ink hover:bg-zz-sunk
      focus-visible:outline-2 focus-visible:outline-offset-2 focus-visible:outline-zz-accent-ink
      ${className ?? ''}`}
  >
    {children}
  </button>
);
