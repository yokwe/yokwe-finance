package yokwe.finance.stock.jp;

import yokwe.finance.data.jpx.StorageJPX;
import yokwe.finance.data.type.DailyValue;
import yokwe.finance.data.type.StockPrice;
import yokwe.finance.data.type.StockInfoJP;
import yokwe.finance.data.type.StockTradeJP;
import yokwe.finance.data.type.StockValueJP;
import yokwe.finance.stock.StorageStock;
import yokwe.util.Storage;

public class StorageStockJP {
	public static final Storage storage = StorageStock.storage.getStorage("jp");

	public static final Storage.LoadSaveFileList<StockInfoJP>
		StockInfoJP     = new Storage.LoadSaveFileList<StockInfoJP>    (StockInfoJP.class, storage, "stock-info-jp.csv");
	public static final Storage.LoadSaveDirectoryList<StockPrice>
		StockPriceOHLCV = StorageJPX.StockPriceOHLCV;


	public static final Storage.LoadSaveDirectoryList<DailyValue>
		StockDiv        = new Storage.LoadSaveDirectoryList<DailyValue>(DailyValue.class,  storage, "stock-div", o -> o + ".csv");
	public static final Storage.LoadSaveDirectoryList<DailyValue>
		StockPrice      = new Storage.LoadSaveDirectoryList<DailyValue>(DailyValue.class,  storage, "stock-price", o -> o + ".csv");
	public static final Storage.LoadSaveDirectoryList<DailyValue>
		StockVol        = new Storage.LoadSaveDirectoryList<DailyValue>(DailyValue.class,  storage, "stock-vol", o -> o + ".csv");


	public static final Storage.LoadSaveFileList<StockValueJP>
		StockValueJP    = StorageJPX.StockValueJPX;
	public static final Storage.LoadSaveFileList<StockTradeJP>
		StockTradeJP    = StorageJPX.StockTradeJPX;

	// fund-latest-price
	public static final Storage.LoadSaveFileList<FundFactor>
		FundFactor = new Storage.LoadSaveFileList<FundFactor>(FundFactor.class, storage, "fund-factor.csv");

}
