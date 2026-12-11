package yokwe.finance.data.jpx;

import java.time.Duration;

import yokwe.finance.data.type.StockCodeJP;
import yokwe.util.Makefile;

public class UpdatePriceHistoryIntraJSON extends UpdateJSON {
	public static Makefile MAKEFILE = Makefile.builder().
		input(StorageJPX.StockCodeName).
		output(StorageJPX.PriceHistoryIntraJSON).
		build();

	public static void main(String[] args) {
		callUpdate();
	}

	public UpdatePriceHistoryIntraJSON() {
		super(StorageJPX.PriceHistoryIntraJSON);
		gracePeriod = Duration.ofHours(8);
	}

	@Override
	protected String getURL(String stockCode) {
		var stockCode4 = StockCodeJP.toStockCode4(stockCode);
		return String.format("https://quote.jpx.co.jp/jpxhp/chartapi/jcgi/qjsonp.cgi?F=json/ja_stk_hist_i&quote=%s/T", stockCode4);
	}
}