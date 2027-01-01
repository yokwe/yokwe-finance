package yokwe.finance.report.stats.list;

import java.util.Arrays;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.PrimitiveIterator;
import java.util.function.DoubleConsumer;
import java.util.stream.IntStream;


// Provide subset of List interface for primitive type int
public final class IntList implements Iterable<Integer> {
	private final int[] array;
	private final int   size;
	private final int   fromIndex;
	private final int   toIndex;


	private IntList(int[] that, int fromIndex, int toIndex) {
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

	public IntList(int[] that) {
		Objects.requireNonNull(that);
		this(that, 0, that.length);
	}
	public IntList(List<Integer> that) {
		Objects.requireNonNull(that);
		this(that.stream().mapToInt(o -> o).toArray());
	}


	public int size() {
		return size;
	}

	public boolean isEmpty() {
		return size() == 0;
	}


	public int get(int index) {
        Objects.checkIndex(index, size);
        return array[fromIndex + index];
	}

	public int getFirst() {
		if (isEmpty()) {
			throw new NoSuchElementException();
		}
		return array[fromIndex];
	}

	public int getLast() {
		if (isEmpty()) {
			throw new NoSuchElementException();
		}
		return array[toIndex - 1];
	}


	public void forEach(DoubleConsumer action) {
		for(int i = fromIndex; i < toIndex; i++) {
			action.accept(array[i]);
		}
	}

	public IntStream stream() {
		return Arrays.stream(array, fromIndex, toIndex);
	}

	@Override
	public PrimitiveIterator.OfInt iterator() {
		return stream().iterator();
	}


	public IntList subList(int fromIndex, int toIndex) {
		var offset = this.fromIndex;
		return new IntList(array, offset + fromIndex, offset + toIndex);
	}
	public IntList subList(IndexRange indexRange) {
		return subList(indexRange.fromIndex(), indexRange.toIndex());
	}

}
