import type { FC, ReactNode } from 'react';

interface TextInputProps {
  children: ReactNode;
  required?: boolean;
  name: string;
  placeholder?: string;
}

export const TextInput: FC<TextInputProps> = ({
  children, required = false, name, placeholder = '',
}) => (
  <label htmlFor={name}>
    <span>{children}</span>
    <input id={name} name={name} placeholder={placeholder} required={required} type="text" />
  </label>
);
