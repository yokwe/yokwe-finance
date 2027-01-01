package yokwe.finance.report.stats.list.operator;

import yokwe.finance.report.stats.list.operator.Operators.ReduceOperator2;

public class Correlation implements ReduceOperator2 {
	private int  count = 0;

	private Mean op_exy = new Mean();
	private Mean op_ex  = new Mean();
	private Mean op_exx = new Mean();
	private Mean op_ey  = new Mean();
	private Mean op_eyy = new Mean();

	private double exy = Double.NaN;
	private double ex  = Double.NaN;
	private double exx = Double.NaN;
	private double ey  = Double.NaN;
	private double eyy = Double.NaN;

	@Override
	public void accept(double x, double y) {
		exy = op_exy.applyAsDouble(x * y);
		ex  = op_ex.applyAsDouble(x);
		exx = op_exx.applyAsDouble(x * x);
		ey  = op_ey.applyAsDouble(y);
		eyy = op_eyy.applyAsDouble(y * y);
		//
		count++;
	}

	@Override
	public double getAsDouble() {
		return (count == 0) ? Double.NaN : (exy - (ex * ey)) / Math.sqrt((exx - (ex * ex)) * (eyy - (ey * ey)));
	}

}
