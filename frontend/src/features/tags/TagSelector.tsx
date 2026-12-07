import { useTagSelector } from './useTagSelector';

import type { FC } from 'react';

export const TagSelector: FC = () => {
  const {
    createTag,
    isSearching,
    selectTag,
    selectedTags,
    suggestionList,
    typedValue,
    updateTypedValue,
  } = useTagSelector();

  return (
    <div>
      <input onChange={updateTypedValue} type="text" value={typedValue} />
      <ol aria-label="Tag suggestions">
        {suggestionList.map((tag) => (
          <li>
            <button key={tag.id} onClick={() => selectTag(tag)} type="button">{tag.name}</button>
          </li>
        ))}

        {!isSearching && typedValue.length !== 0 && (
        <li>
          <button
            aria-label="Create tag"
            onClick={createTag}
            type="button"
          >
            Create "
            {typedValue}
            " tag
          </button>
        </li>
        )}
      </ol>

      <ul aria-label="Selected tags">
        {selectedTags.map((tag) => (
          <li key={tag.id}>
            <input name="taxonomyIds" type="hidden" value={tag.id} />
            {tag.name}
          </li>
        ))}
      </ul>
    </div>
  );
};
