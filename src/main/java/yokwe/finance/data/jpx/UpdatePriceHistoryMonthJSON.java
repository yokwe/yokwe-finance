package yokwe.finance.data.jpx;

import java.time.Duration;

import yokwe.finance.data.type.StockCodeJP;
import yokwe.util.Makefile;

public class UpdatePriceHistoryMonthJSON extends UpdateJSON {
	public static Makefile MAKEFILE = Makefile.builder().
		input(StorageJPX.StockCodeName).
		output(StorageJPX.PriceHistoryMonthJSON).
		build();

	public static void main(String[] args) {
		callUpdate();
	}

	public UpdatePriceHistoryMonthJSON() {
		super(StorageJPX.PriceHistoryMonthJSON);
		gracePeriod = Duration.ofHours(8);
	}

	@Override
	protected String getURL(String stockCode) {
		var stockCode4 = StockCodeJP.toStockCode4(stockCode);
		return String.format("https://quote.jpx.co.jp/jpxhp/chartapi/jcgi/qjsonp.cgi?F=json/ja_stk_hist_m&quote=%s/T", stockCode4);
	}
}