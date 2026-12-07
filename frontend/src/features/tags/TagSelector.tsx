import { type FC } from "react";

import { useTagSelector } from "./useTagSelector";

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
      <input type="text" onChange={updateTypedValue} value={typedValue} />
      <ol aria-label="Tag suggestions">
        {suggestionList.map((tag) => (
          <li>
            <button type="button" onClick={() => selectTag(tag)} key={tag.id}>{tag.name}</button>
          </li>
        ))}

        {!isSearching && typedValue.length !== 0 && <li>
          <button type="button"
            aria-label="Create tag"
            onClick={createTag}
          >Create "{typedValue}" tag</button>
        </li>}
      </ol>

      <ul aria-label="Selected tags">
        {selectedTags.map(tag =>
          <li key={tag.id}>
            <input type="hidden" value={tag.id} name="taxonomyIds" />
            {tag.name}
          </li>
        )}
      </ul>
    </div>
  )
};
