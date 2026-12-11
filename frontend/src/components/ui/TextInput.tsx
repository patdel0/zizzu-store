import styles from './TextInput.module.css';

import type { FC, ReactNode } from 'react';

/* eslint-disable react/require-default-props -- React 19 uses parameter defaults. */
interface TextInputProps {
  children: ReactNode;
  required?: boolean;
  name: string;
  placeholder?: string;
  large?: boolean;
}
/* eslint-enable react/require-default-props */

export const TextInput: FC<TextInputProps> = ({
  children, required = false, name, placeholder = undefined, large = false,
}) => (
  <label className={styles.field} htmlFor={name}>
    <span className={styles.label}>{children}</span>
    <input
      className={large ? `${styles.input} ${styles.large}` : styles.input}
      id={name}
      name={name}
      placeholder={placeholder}
      required={required}
      type="text"
    />
  </label>
);
