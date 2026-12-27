import { useCallback, useEffect, useRef, useState } from 'react';

/** Loads data when the screen opens. Returns the data, an error text, and a function that loads it again. */
export function useLoad(load) {
  const [data, setData] = useState(null);
  const [error, setError] = useState('');
  const lastRequest = useRef(0);

  const reload = useCallback(async () => {
    lastRequest.current += 1;
    const thisRequest = lastRequest.current;
    let result = null;
    let problem = '';
    try {
      result = await load();
    } catch (e) {
      problem = e.message;
    }
    // A slow old answer must not replace a newer one.
    if (thisRequest !== lastRequest.current) return;
    if (!problem) setData(result);
    setError(problem);
  }, [load]);

  useEffect(() => {
    reload();
  }, [reload]);

  return { data, error, reload };
}
