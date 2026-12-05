package yokwe.finance.report.etf;

import yokwe.finance.report.StorageReport;
import yokwe.util.Storage;

public class StorageReportETF {
	static final Storage storage = StorageReport.storage.getStorage("etf");

	//
	// package
	//

	static final Storage.LoadSaveFileList<ReportForm>
		ReportCSV = new Storage.LoadSaveFileList<ReportForm>(ReportForm.class, storage, "report-etf.csv");
	static final Storage.LoadSaveFile
		ReportODS = new Storage.LoadSaveFile(storage, "report-etf.ods");
}
