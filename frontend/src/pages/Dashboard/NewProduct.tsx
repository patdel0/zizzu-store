import styles from './NewProduct.module.css';
import { useNewProductForm } from './useNewProductForm';
import { Button } from '../../components/ui/Button';
import { TextInput } from '../../components/ui/TextInput';
import { TagSelector } from '../../features/tags/TagSelector';

import type { FC } from 'react';

export const NewProduct: FC = () => {
  const { status, handleSubmit } = useNewProductForm();

  return (
    <div className={styles.page}>
      <h1 className={styles.title}>New product</h1>
      {status ? <p className={styles.status} role="status">{status}</p> : null}
      <form action={handleSubmit} className={styles.form}>
        <div className={styles.panels}>
          <section aria-labelledby="product-details" className={styles.panel}>
            <header className={styles.panelHeader}>
              <h2 className={styles.sectionTitle} id="product-details">Details</h2>
              <p className={styles.hint}>Name and description shown on the product page.</p>
            </header>
            <TextInput required name="name">Product name</TextInput>
            <TextInput
              large
              required
              name="details"
              placeholder="Describe the cut, fabric and fit…"
            >
              Description
            </TextInput>
          </section>
          <section aria-labelledby="product-tags" className={styles.panel}>
            <header className={styles.panelHeader}>
              <h2 className={styles.sectionTitle} id="product-tags">Tags</h2>
            </header>
            <TagSelector />
          </section>
        </div>
        <div className={styles.actions}>
          <Button className={styles.submit} type="submit">Create product</Button>
        </div>
      </form>
    </div>
  );
};
