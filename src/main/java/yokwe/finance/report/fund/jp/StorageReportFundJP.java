package yokwe.finance.report.fund.jp;

import yokwe.finance.report.fund.StorageFund;
import yokwe.util.Storage;

public class StorageReportFundJP {
	static final Storage storage = StorageFund.storage.getStorage("jp");

	//
	// package
	//

	static final Storage.LoadSaveFile
		ReportODS = new Storage.LoadSaveFile(storage, "report-fund-jp.ods");
//	static final Storage.LoadSaveFile
//		ReportCSV = new Storage.LoadSaveFile(storage, "report-fund-jp.csv");
}
