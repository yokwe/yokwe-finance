package yokwe.finance.report.stats.subArray.operator;

import yokwe.finance.report.stats.subArray.Operators.ReduceOperator2;
import yokwe.util.UnexpectedException;

public final class ROR_NoReinvest implements ReduceOperator2 {
	private static final org.slf4j.Logger logger = yokwe.util.LoggerUtil.getLogger();

	// https://www.nikkei.com/help/contents/markets/fund/
	//	分配金受取基準価格
	//	受け取った分配金の合計額を基準価格に足した値です。
	//	【計算内容】
	//	<計算式>基準価格 + 分配金累計
	//	<例>基準価格が15000、分配金累計が100の場合、15000+100=15100。分配金は税引き前。

	private double totalDiv = 0;
	private double value    = Double.NaN;

	@Override
	public void accept(double price, double div) {
		// sanity check
		if (Double.isInfinite(price)) {
			logger.error("price is infinite");
			logger.error("  price {}", Double.toString(price));
			throw new UnexpectedException("price is infinite");
		}
		if (Double.isInfinite(div)) {
			logger.error("div is infinite");
			logger.error("  div {}", Double.toString(div));
			throw new UnexpectedException("div is infinite");
		}

		// update for later use
		totalDiv += div;
		value = price + totalDiv;
	}

	@Override
	public double getAsDouble() {
		return value;
	}
}