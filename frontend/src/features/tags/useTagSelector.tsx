import { useEffect, useState } from 'react';

import type { ChangeEvent } from 'react';

export interface Tag {
  id: number;
  name: string;
}

export interface TagSelectorState {
  createTag: () => Promise<void>;
  isSearching: boolean;
  selectTag: () => void;
  selectedTags: Tag[];
  suggestionList: Tag[];
  typedValue: string;
  updateTypedValue: void;
}

export const useTagSelector = (): TagSelectorState => {
  const SUGGESTION_COUNT = 3;
  const [suggestionList, setSuggestionList] = useState<Tag[]>([]);
  const [selectedTags, setSelectedTags] = useState<Tag[]>([]);
  const [isSearching, setIsSearching] = useState<boolean>(true);
  const [typedValue, setTypedValue] = useState('');

  useEffect(() => {
    if (typedValue.length == 0) return void setSuggestionList([]);

    setIsSearching(true);
    const fetchData = async () => {
      const response = await fetch(`${import.meta.env.VITE_API_URL}/taxonomies?size=${SUGGESTION_COUNT}&name=${typedValue}`);
      const data = await response.json();

      setSuggestionList(data);
      setIsSearching(false);
    };

    const timeoutId = setTimeout(fetchData, 300);

    return () => {
      clearTimeout(timeoutId);
    };
  }, [typedValue]);

  const createTag = async () => {
    const csrfToken = await cookieStore.get('XSRF-TOKEN');

    const response = await fetch(`${import.meta.env.VITE_API_URL}/taxonomies`, {
      method: 'POST',
      credentials: 'include',
      headers: {
        'Content-Type': 'application/json',
        ...(csrfToken && { 'X-XSRF-TOKEN': csrfToken.value }),
      },
      body: JSON.stringify({ name: typedValue }),
    });
    const data = await response.json();

    setSelectedTags((prev) => [...prev, data]);
    setTypedValue('');
  };

  const updateTypedValue = (event: ChangeEvent<HTMLInputElement>) => {
    if (event.target == null) {
      return;
    }

    setTypedValue(event.target.value);
  };

  const hasTag = (list: Tag[], tag: Tag) => list.some((currentTag) => currentTag.id === tag.id);

  const selectTag = (tag: Tag) => {
    setSelectedTags((prev) => (hasTag(prev, tag) ? prev : [...prev, tag]));
    setTypedValue('');
  };

  return {
    createTag,
    isSearching,
    selectTag,
    selectedTags,
    suggestionList,
    typedValue,
    updateTypedValue,
  };
};
