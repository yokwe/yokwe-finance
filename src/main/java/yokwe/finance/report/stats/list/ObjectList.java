package yokwe.finance.report.stats.list;

import java.util.Arrays;
import java.util.Iterator;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.stream.Stream;


// Provide subset of List interface for primitive type T
public class ObjectList<T> implements Iterable<T> {
	protected final T[] array;
	protected final int size;
	protected final int fromIndex;
	protected final int toIndex;


	protected ObjectList(T[] that, int fromIndex, int toIndex) {
		Objects.requireNonNull(that);
		// sanity check
        if (fromIndex < 0) {
			throw new IndexOutOfBoundsException("fromIndex = %d".formatted(fromIndex));
		}
        if (that.length < toIndex) {
			throw new IndexOutOfBoundsException("length = %d  toIndex = %d".formatted(that.length, toIndex));
		}
        if (toIndex < fromIndex) {
        	throw new IllegalArgumentException("toIndex(%d) < fromIndex(%d)".formatted(toIndex, fromIndex));
		}

		this.array     = that;
		this.size      = toIndex - fromIndex;
		this.fromIndex = fromIndex;
		this.toIndex   = toIndex;
	}

	public ObjectList(T[] that) {
		Objects.requireNonNull(that);
		this(that, 0, that.length);
	}

	// public ObjectList(List<T> that);

	public int size() {
		return size;
	}

	public boolean isEmpty() {
		return size() == 0;
	}


	public T get(int index) {
        Objects.checkIndex(index, size);
        return array[fromIndex + index];
	}

	public T getFirst() {
		if (isEmpty()) {
			throw new NoSuchElementException();
		}
		return array[fromIndex];
	}

	public T getLast() {
		if (isEmpty()) {
			throw new NoSuchElementException();
		}
		return array[toIndex - 1];
	}

	public Stream<T> stream() {
		return Arrays.stream(array, fromIndex, toIndex);
	}

	@Override
	public Iterator<T> iterator() {
		return stream().iterator();
	}

}
