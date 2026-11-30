import { type FC } from "react";

import { useTagSelector } from "./useTagSelector";

export const TagSelector: FC = () => {
  const {
    createTag,
    isNewTagRequired,
    selectTag,
    selectedTags,
    suggestionList,
    typedValue,
    updateTypedValue,
  } = useTagSelector();

  return (
    <div>
      <input type="text" onChange={updateTypedValue} />
      <ol aria-label="Tag suggestions">
        {isNewTagRequired && <button type="button" onClick={createTag}>Create {typedValue} tag</button>}
        {suggestionList.map((tag) => <button type="button" onClick={() => selectTag(tag)} key={tag.id}>{tag.name}</button>)}
      </ol>

      <ul aria-label="Selected tags">
        {selectedTags.map(tag => <li key={tag.id}>{tag.name}</li>)}
      </ul>
    </div>
  )
};
