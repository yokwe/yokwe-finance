package yokwe.finance.report.stats.doublearray;

import yokwe.util.UnexpectedException;

public class RoR {
	private static final org.slf4j.Logger logger = yokwe.util.LoggerUtil.getLogger();

	public static final class Reinvest implements ToDoubleFromDoubleArray2 {
		// https://www.nikkei.com/help/contents/markets/fund/
		// 分配金再投資基準価格
		// 分配金を受け取らず、その分を元本に加えて運用を続けたと想定して算出する基準価格です。
		// 複数の投資信託の運用実績を比較するときなどは、分配金再投資ベースの基準価格の騰落率を使うのが一般的です。
		//
		// 【計算内容】
		// <計算式>前営業日の分配金再投資基準価格 × (1+日次リターン)
		// <例>前営業日の分配金再投資基準価格が15000、日次リターンが1%の場合、15000×(1+0.01)=15150。
		//
		// 設定日の場合、前営業日の分配金再投資基準価格と基準価格を通常10000(※1)、日次リターンを「設定日の基準価格÷前営業日基準価格-1」として計算する。
		// 決算日に分配金が出た場合は、日次リターンを「（当日の基準価格＋分配金）÷前営業日基準価格 -1」として計算する。分配金は税引き前。
		// （※1）当初元本の設定がある場合は当初元本価格を使用。

		private boolean lastPriceHasValue;
		private double  lastPrice;
		private double  value;

		public Reinvest() {
			this.lastPriceHasValue   = false;
			this.value = Double.NaN;
		}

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

			double reinvestedPrice;
			if (lastPriceHasValue) {
				double dailyReturn = (price + div) / lastPrice;
				reinvestedPrice = value * dailyReturn;
			} else {
				// reinvestedPrice = lastReinvestedValue * (price + div) / lastPrice
				// reinvestedPrice = price * (price + div) / price
				// reinvestedPrice = price + div
				reinvestedPrice   = price + div;
				lastPriceHasValue = true;
			}

			// update for next iteration
			lastPrice = price;
			value     = reinvestedPrice;
		}

		@Override
		public double getAsDouble() {
			return value;
		}
	}

	public static final class NoReinvest implements ToDoubleFromDoubleArray2 {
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
}
