import {
  render, screen, waitFor, within,
} from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { http, HttpResponse } from 'msw';

import { TagSelector } from '../../../src/features/tags/TagSelector';
import { server } from '../../msw/server';

const tags = [
  { id: 0, name: 'lan' },
  { id: 1, name: 'lxn' },
  { id: 2, name: 'lin0' },
];

describe('TagSelector', () => {
  beforeEach(() => {
    server.use(
      http.get(`${import.meta.env.VITE_API_URL}/taxonomies`, ({ request }) => {
        const name = new URL(request.url).searchParams.get('name') ?? '';
        const matchingTags = tags.filter((tag) => tag.name.toLowerCase().includes(name.toLowerCase()));

        return HttpResponse.json(matchingTags);
      }),
    );

    render(<TagSelector />);
  });

  describe('feature: provide tag suggestions', () => {
    it('narrows the suggestions as the admin types', async () => {
      const user = userEvent.setup();
      const textbox = screen.getByRole('textbox');
      const suggestions = within(screen.getByRole('list', { name: 'Tag suggestions' }));

      expect(suggestions.queryAllByRole('button')).toHaveLength(0);

      await user.type(textbox, 'lin');

      await waitFor(() => {
        const items = suggestions.getAllByRole('button');

        expect(items).toHaveLength(2); // accounts for the "create tag"  button
        expect(items[0]).toHaveTextContent('lin0');
      });
    });
  });

  describe('feature: add tags', () => {
    describe('the typed tag exists in suggestion list', () => {
      const user = userEvent.setup();
      const addNewTag = async () => {
        const textbox = screen.getByRole('textbox');
        const suggestions = within(screen.getByRole('list', { name: 'Tag suggestions' }));

        await user.type(textbox, 'Lin');

        const selectedTag = await suggestions.findByText('lin0');
        await user.click(selectedTag);

        return selectedTag;
      };

      it('adds the tag to the selected list', async () => {
        await addNewTag();

        const selectedTags = within(screen.getByRole('list', { name: 'Selected tags' }));
        const addedTag = await selectedTags.findByText('lin0');
        expect(addedTag).toBeInTheDocument();
      });

      it('does not add the same tag if already in selected list', async () => {
        const selectedTag = await addNewTag();

        const selectedTags = within(screen.getByRole('list', { name: 'Selected tags' }));
        const selectedTagsBefore = selectedTags.getAllByRole('listitem').length;
        const addedTag = await selectedTags.findByText('lin0');
        expect(addedTag).toBeInTheDocument();
        expect(selectedTagsBefore).toBe(1);

        await user.click(selectedTag);
        const selectedTagsAfter = selectedTags.getAllByRole('listitem').length;
        expect(selectedTagsAfter).toBe(1);
      });

      it('clears the input field once added', async () => {
        await addNewTag();

        const textbox = screen.getByRole('textbox');
        expect(textbox).toHaveValue('');
      });
    });

    describe('the typed tag does not exist yet', () => {
      const user = userEvent.setup();
      const createTag = async () => {
        server.use(
          http.post(`${import.meta.env.VITE_API_URL}/taxonomies`, async ({ request }) => {
            const body = await request.json() as { name: string };
            return HttpResponse.json({ id: 3, name: body.name }, { status: 201 });
          }),
        );

        const textbox = screen.getByRole('textbox');

        await user.type(textbox, 'Lingerie');

        const addTagButton = await screen.findByRole('button', { name: 'Create tag' });
        await user.click(addTagButton);
      };
      it('adds the newly created tag to the selected list', async () => {
        await createTag();
        const selectedTags = within(screen.getByRole('list', { name: 'Selected tags' }));
        const createdTag = await selectedTags.findByText('Lingerie');
        expect(createdTag).toBeInTheDocument();
      });

      it('clears the input field once created', async () => {
        await createTag();

        const textbox = screen.getByRole('textbox');
        expect(textbox).toHaveValue('');
      });

      it('removes the "Create tag" button on creation', async () => {
        await createTag();

        const createTagButton = screen.queryByRole('button', { name: 'Create tag' });
        expect(createTagButton).not.toBeInTheDocument();
      });
    });
  });
});
