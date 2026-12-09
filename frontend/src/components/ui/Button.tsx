import type { ComponentPropsWithoutRef, FC } from 'react';

export const Button: FC<ComponentPropsWithoutRef<'button'>> = ({
  children,
  type = 'button',
  ...props
}) => (
  <button type={type === 'submit' ? 'submit' : 'button'} {...props}>{children}</button>
);
