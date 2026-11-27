package yokwe.finance.report.etf;

import yokwe.finance.report.StorageReport;
import yokwe.util.Storage;

public class StorageReportETF {
	public static final Storage storage = StorageReport.storage.getStorage("etf");

	public static final Storage.LoadSaveFileList<ReportForm>
		ReportETF = new Storage.LoadSaveFileList<ReportForm>(ReportForm.class, storage, "etf-info.csv");

}
