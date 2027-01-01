package yokwe.finance.report.stats.list;

import java.time.LocalDate;
import java.util.List;

public class DateList extends ObjectList<LocalDate> {
	public DateList(LocalDate[] that) {
		super(that);
	}
	public DateList(List<LocalDate> that) {
		super(that.toArray(LocalDate[]::new));
	}


	public DateList(LocalDate[] that, int fromIndex, int toIndex) {
		super(that, fromIndex, toIndex);
	}

	public DateList subList(int fromIndex, int toIndex) {
		var offset = this.fromIndex;
		return new DateList(array, offset + fromIndex, offset + toIndex);
	}
	public DateList subList(IndexRange indexRange) {
		return subList(indexRange.fromIndex(), indexRange.toIndex());
	}
}
