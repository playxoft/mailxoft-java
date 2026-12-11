package com.playxoft.mailxoft;

import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.function.Function;

/**
 * One page of a list. Lists are newest first; pass {@link #getNextCursor()} as the cursor of the
 * next call, or use the {@code listAll} methods, which do it for you.
 *
 * @param <T> the item type
 */
public final class Page<T> {
  private final List<T> data;
  private final String nextCursor;

  private Page(List<T> data, String nextCursor) {
    this.data = data;
    this.nextCursor = nextCursor;
  }

  static <T> Function<JsonObject, Page<T>> of(Function<JsonObject, T> item) {
    return json -> new Page<>(json.list("data", item), json.string("next_cursor"));
  }

  /** The items of this page. */
  public List<T> getData() {
    return data;
  }

  /** The cursor of the next page, or null on the last page. */
  public String getNextCursor() {
    return nextCursor;
  }

  /** Whether there is a next page. */
  public boolean hasMore() {
    return nextCursor != null && !nextCursor.isEmpty();
  }

  /** Every item of a list, fetching pages as the loop goes. */
  static <T> Iterable<T> all(Map<String, String> query, Function<Map<String, String>, Page<T>> fetch) {
    return () -> new Iterator<T>() {
      private String cursor = query.get("cursor");
      private Iterator<T> items = null;
      private boolean last = false;

      @Override
      public boolean hasNext() {
        while (items == null || !items.hasNext()) {
          if (last) {
            return false;
          }
          Page<T> page = fetch.apply(Transport.withValue(query, "cursor", cursor));
          items = page.getData().iterator();
          cursor = page.getNextCursor();
          last = !page.hasMore();
        }
        return true;
      }

      @Override
      public T next() {
        if (!hasNext()) {
          throw new NoSuchElementException();
        }
        return items.next();
      }
    };
  }
}
