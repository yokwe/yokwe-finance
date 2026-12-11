package yokwe.finance.data.jpx;

import java.time.Duration;

import yokwe.finance.data.type.StockCodeJP;
import yokwe.util.Makefile;

public class UpdateStockDetailJSON extends UpdateJSON {
	public static Makefile MAKEFILE = Makefile.builder().
		input(StorageJPX.StockCodeName).
		output(StorageJPX.StockDetailJSON).
		build();

	public static void main(String[] args) {
		callUpdate();
	}

	public UpdateStockDetailJSON() {
		super(StorageJPX.StockDetailJSON);
		gracePeriod = Duration.ofHours(8);
	}

	@Override
	protected String getURL(String stockCode) {
		var stockCode4 = StockCodeJP.toStockCode4(stockCode);
		return String.format("https://quote.jpx.co.jp/jpxhp/jcgi/wrap/qjsonp.aspx?F=ctl/stock_detail&qcode=%s", stockCode4);
	}
}
