package yokwe.finance.report.etf;

import yokwe.finance.report.StorageReport;
import yokwe.util.Storage;

public class StorageReportETF {
	public static final Storage storage = StorageReport.storage.getStorage("etf");

	public static final Storage.LoadSaveFileList<ReportForm>
		ReportCSV = new Storage.LoadSaveFileList<ReportForm>(ReportForm.class, storage, "report-etf.csv");

	public static final Storage.LoadSaveFile
		ReportODS = new Storage.LoadSaveFile(storage, "report-etf.ods");
}
