package yokwe.finance.report.stats.list.operator;

import java.util.Objects;
import java.util.function.DoubleBinaryOperator;
import java.util.function.DoubleConsumer;
import java.util.function.DoubleSupplier;
import java.util.function.DoubleUnaryOperator;

import yokwe.finance.report.stats.list.DoubleList;
import yokwe.finance.report.stats.online.DoubleBiConsumer;
import yokwe.util.UnexpectedException;

public final class Operators {
	private static final org.slf4j.Logger logger = yokwe.util.LoggerUtil.getLogger();

	//
	// Map
	//
	public interface MapOperator extends DoubleUnaryOperator {
		@Override
		double applyAsDouble(double operand);

		default double[] map(DoubleList list) {
			Objects.requireNonNull(list);
			double[] ret = new double[list.size()];
			int i = 0;
			for(var e: list) {
				ret[i++] = applyAsDouble(e);
			}
			return ret;
		}
		default double   reduce(DoubleList list) {
			Objects.requireNonNull(list);
			double ret = Double.NaN;
			for(var e: list) {
				ret = applyAsDouble(e);
			}
			return ret;
		}
	}
	public interface MapOperator2 extends DoubleBinaryOperator {
		@Override
		double applyAsDouble(double left, double right);

		default double[] map(DoubleList left, DoubleList right) {
			Objects.requireNonNull(left);
			Objects.requireNonNull(right);
			if (left.size() != right.size()) {
				logger.error("size not equals");
				logger.error("  left   {}", left.size());
				logger.error("  right  {}", right.size());
				throw new UnexpectedException("size not equals");
			}

			var itL = left.iterator();
			var itR = right.iterator();
			int i = 0;
			var ret = new double[left.size()];
			while(itL.hasNext() && itR.hasNext()) {
				ret[i++] = applyAsDouble(itL.next(), itR.next());
			}
			return ret;
		}
		default double   reduce(DoubleList left, DoubleList right) {
			Objects.requireNonNull(left);
			Objects.requireNonNull(right);
			if (left.size() != right.size()) {
				logger.error("size not equals");
				logger.error("  left   {}", left.size());
				logger.error("  right  {}", right.size());
				throw new UnexpectedException("size not equals");
			}

			double ret = Double.NaN;
			var itL = left.iterator();
			var itR = right.iterator();
			while(itL.hasNext() && itR.hasNext()) {
				ret = applyAsDouble(itL.next(), itR.next());
			}
			return ret;
		}
	}

	//
	// Reduce
	//
	public interface ReduceOperator extends DoubleConsumer, DoubleSupplier {
		@Override
		void accept(double value);

		@Override
		double getAsDouble();

		default double reduce(DoubleList list) {
			Objects.requireNonNull(list);
			for(var e: list) {
				accept(e);
			}
			return getAsDouble();
		}
	}
	public interface ReduceOperator2 extends DoubleBiConsumer, DoubleSupplier {
		@Override
		void accept(double left, double right);

		@Override
		double getAsDouble();

		default double reduce(DoubleList left, DoubleList right) {
			Objects.requireNonNull(left);
			Objects.requireNonNull(right);
			if (left.size() != right.size()) {
				logger.error("size not equals");
				logger.error("  left   {}", left.size());
				logger.error("  right  {}", right.size());
				throw new UnexpectedException("size not equals");
			}

			var itL = left.iterator();
			var itR = right.iterator();
			while(itL.hasNext() && itR.hasNext()) {
				accept(itL.next(), itR.next());
			}
			return getAsDouble();
		}
	}
}
