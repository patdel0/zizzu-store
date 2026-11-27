import { useEffect, useState, type ChangeEvent, type FC } from "react";

interface Tag {
  id: number;
  name: string;
}

export const TagSelector: FC = () => {
  const SUGGESTION_COUNT = 3;
  const [typedValue, setTypedValue] = useState("");
  const [suggestionList, setSuggestionList] = useState([]);

  const updateTypedValue = (event: ChangeEvent<HTMLInputElement>) => {
    if (event.target == null) {
      return;
    }

    setTyped(event.target.value);
  }

  useEffect(() => {
    if (typedValue.length == 0) return setSuggestionList([]);

    const controller = new AbortController();
    const fetchData = async () => {

      const response = await fetch(`${import.meta.env.VITE_API_URL}/taxonomies?size=${SUGGESTION_COUNT}&name=${typedValue}`);
      const data = await response.json();

      setSuggestionList(data);
    }

    const timeoutId = setTimeout(fetchData, 300);

    return () => {
      clearTimeout(timeoutId);
    }
  }, [typedValue]);

  return (
    <div>
      <input type="text" onChange={updateTypedValue} />
      <ol>
        {suggestionList.map((tag: Tag) => <li key={tag.id}>{tag.name}</li>)}
      </ol>
    </div>
  )
};
