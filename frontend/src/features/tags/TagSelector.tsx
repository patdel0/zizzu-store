import styles from './TagSelector.module.css';
import { useTagSelector } from './useTagSelector';
import inputStyles from '../../components/ui/TextInput.module.css';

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
    <div className="flex flex-col gap-3 text-left text-sm">
      <div className="relative">
        <input
          aria-label="Add tag"
          className={inputStyles.input}
          onChange={updateTypedValue}
          placeholder="Search or create a tag"
          type="text"
        />

        <ol
          aria-label="Tag suggestions"
          className={styles.suggestions}
        >
          {suggestionList.map((tag) => (
            <li key={tag.id}>
              <button
                className={styles.suggestionButton}
                onClick={() => selectTag(tag)}
                type="button"
              >
                {tag.name}
              </button>
            </li>
          ))}

          {!isSearching && (
            <li>
              <button
                aria-label="Create tag"
                className={styles.createButton}
                onClick={createTag}
                type="button"
              >
                {`Create "${typedValue}" tag`}
              </button>
            </li>
          )}
        </ol>
      </div>

      <ul aria-label="Selected tags" className="flex flex-wrap gap-2">
        {selectedTags.map((tag) => (
          <li key={tag.id} className={styles.selectedTag}>
            <input name="taxonomyIds" type="hidden" value={tag.id} />
            {tag.name}
          </li>
        ))}
      </ul>
    </div>
  );
};
