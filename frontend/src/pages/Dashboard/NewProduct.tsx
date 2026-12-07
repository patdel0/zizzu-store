import { useNewProductForm } from './useNewProductForm';
import { Button } from '../../components/ui/Button';
import { TextInput } from '../../components/ui/TextInput';
import { TagSelector } from '../../features/tags/TagSelector';

import type { FC } from 'react';

export const NewProduct: FC = () => {
  const { status, handleSubmit } = useNewProductForm();

  return (
    <div>
      <h1>New product</h1>
      {status ? <div>{status}</div> : null}
      <form action={handleSubmit}>
        <div>
          <TextInput required name="name">Product name</TextInput>
          <TextInput required name="details">Description</TextInput>
        </div>
        <h2>Tags</h2>
        <TagSelector />
        <Button type="submit">Create product</Button>
      </form>
    </div>
  );
};
