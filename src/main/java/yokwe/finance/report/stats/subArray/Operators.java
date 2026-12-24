package yokwe.finance.report.stats.subArray;

import java.util.function.DoubleBinaryOperator;
import java.util.function.DoubleConsumer;
import java.util.function.DoubleSupplier;
import java.util.function.DoubleUnaryOperator;

import yokwe.finance.report.stats.online.DoubleBiConsumer;

public final class Operators {
	//
	// Map
	//
	public interface MapOperator extends DoubleUnaryOperator {
		@Override
		double applyAsDouble(double operand);
	}
	public interface MapOperator2 extends DoubleBinaryOperator {
		@Override
		double applyAsDouble(double left, double right);
	}

	//
	// Reduce
	//
	public interface ReduceOperator extends DoubleConsumer, DoubleSupplier {
		@Override
		void accept(double value);

		@Override
		double getAsDouble();
	}
	public interface ReduceOperator2 extends DoubleBiConsumer, DoubleSupplier {
		@Override
		void accept(double left, double right);

		@Override
		double getAsDouble();
	}
}
