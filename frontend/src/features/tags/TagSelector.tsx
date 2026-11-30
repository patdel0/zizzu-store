import { type FC } from "react";

import { useTagSelector } from "./useTagSelector";

export const TagSelector: FC = () => {
  const { updateTypedValue, suggestionList, createTag, typedValue, isNewTagRequired, selectedTags } = useTagSelector();

  return (
    <div>
      <input type="text" onChange={updateTypedValue} />
      <ol aria-label="Tag suggestions">
        {isNewTagRequired && <button type="button" onClick={createTag}>Create {typedValue} tag</button>}
        {suggestionList.map((tag) => <li key={tag.id}>{tag.name}</li>)}
      </ol>

      <ul aria-label="Selected tags">
        {selectedTags.map(tag => <li key={tag.id}>{tag.name}</li>)}
      </ul>
    </div>
  )
};
