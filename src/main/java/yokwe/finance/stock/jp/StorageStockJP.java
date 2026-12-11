package yokwe.finance.stock.jp;

import yokwe.finance.data.jpx.StorageJPX;
import yokwe.finance.data.type.DailyValue;
import yokwe.finance.data.type.StockPrice;
import yokwe.finance.data.type.StockInfoJP;
import yokwe.finance.stock.StorageStock;
import yokwe.util.Storage;

public class StorageStockJP {
	static final Storage storage = StorageStock.storage.getStorage("jp");

	//
	// public
	//

	public static final Storage.LoadSaveDirectoryList<StockPrice>
		PriceHistoryDayCSV = StorageJPX.PriceHistoryDayCSV;

	public static final Storage.LoadSaveFileList<StockInfoJP>
		StockInfoJP     = new Storage.LoadSaveFileList<StockInfoJP>    (StockInfoJP.class, storage, "stock-info-jp.csv");
	public static final Storage.LoadSaveDirectoryList<DailyValue>
		StockDiv        = new Storage.LoadSaveDirectoryList<DailyValue>(DailyValue.class,  storage, "stock-div", o -> o + ".csv");
	public static final Storage.LoadSaveDirectoryList<DailyValue>
		StockPrice      = new Storage.LoadSaveDirectoryList<DailyValue>(DailyValue.class,  storage, "stock-price", o -> o + ".csv");
	public static final Storage.LoadSaveDirectoryList<DailyValue>
		StockVol        = new Storage.LoadSaveDirectoryList<DailyValue>(DailyValue.class,  storage, "stock-vol", o -> o + ".csv");

	//
	// pacakge
	//
	static final Storage.LoadSaveFileList<FundFactor>
		FundFactor = new Storage.LoadSaveFileList<FundFactor>(FundFactor.class, storage, "fund-factor.csv");

}
