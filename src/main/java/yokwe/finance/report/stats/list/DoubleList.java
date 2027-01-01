package yokwe.finance.report.stats.list;

import java.util.Arrays;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.PrimitiveIterator;
import java.util.function.DoubleConsumer;
import java.util.stream.DoubleStream;


// Provide subset of List interface for primitive type double
public class DoubleList implements Iterable<Double> {
	private final double[] array;
	private final int      size;
	private final int      fromIndex;
	private final int      toIndex;


	private DoubleList(double[] that, int fromIndex, int toIndex) {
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

	public DoubleList(double[] that) {
		Objects.requireNonNull(that);
		this(that, 0, that.length);
	}
	public DoubleList(List<Double> that) {
		Objects.requireNonNull(that);
		this(that.stream().mapToDouble(o -> o).toArray());
	}


	public int size() {
		return size;
	}

	public boolean isEmpty() {
		return size() == 0;
	}


	public double get(int index) {
        Objects.checkIndex(index, size);
        return array[fromIndex + index];
	}

	public double getFirst() {
		if (isEmpty()) {
			throw new NoSuchElementException();
		}
		return array[fromIndex];
	}

	public double getLast() {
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

	public DoubleStream stream() {
		return Arrays.stream(array, fromIndex, toIndex);
	}

	@Override
	public PrimitiveIterator.OfDouble iterator() {
		return stream().iterator();
	}


	public DoubleList subList(int fromIndex, int toIndex) {
		var offset = this.fromIndex;
		return new DoubleList(array, offset + fromIndex, offset + toIndex);
	}
	public DoubleList subList(IndexRange indexRange) {
		return subList(indexRange.fromIndex(), indexRange.toIndex());
	}


}
