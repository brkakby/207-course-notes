import java.util.Iterator;
import java.util.NoSuchElementException;

/**
 * Exercise (Chapter 7: Collections) — making a class {@code Iterable}.
 *
 * A class that implements {@code Iterable<E>} can be used in an enhanced
 * for-loop ("for-each"). {@code Week} already declares
 * {@code implements Iterable<String>}, but its {@link #iterator()} method is not
 * finished. Complete it so it yields the seven days in order (Sunday first).
 * Edit only this file.
 *
 * How iteration works: {@code for (String day : week)} calls {@code week.iterator()}
 * once to get an {@code Iterator<String>}, then repeatedly calls {@code hasNext()}
 * and {@code next()} on it.
 *
 * Relevant reading: Chapter 7. Collections.
 */
public class Week implements Iterable<String> {

  private final String[] days = {
    "Sunday", "Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday"
  };

  /**
   * Returns the day at the given index (0 = Sunday ... 6 = Saturday).
   *
   * @param i the index
   * @return the day name at that index
   */
  public String getDay(int i) {
    return days[i];
  }

  @Override
  public Iterator<String> iterator() {
    return new DayIterator();
  }

  /**
   * Walks through the days of the week in order, starting at Sunday.
   *
   * <p>This is an inner class, so it can read the enclosing Week's {@code days}
   * array directly. Each call to {@link Week#iterator()} creates a new one, so two
   * loops over the same Week do not interfere with each other.
   */
  private class DayIterator implements Iterator<String> {

    /** The index of the day that {@link #next()} will return. */
    private int nextIndex = 0;

    @Override
    public boolean hasNext() {
      return nextIndex < days.length;
    }

    @Override
    public String next() {
      if (!hasNext()) {
        throw new NoSuchElementException("the week has no more days");
      }
      String day = days[nextIndex];
      nextIndex++;
      return day;
    }
  }

  /** Prints each day of the week, one per line. */
  public static void main(String[] args) {
    Week week = new Week();
    for (String day : week) {
      System.out.println(day);
    }
  }
}
