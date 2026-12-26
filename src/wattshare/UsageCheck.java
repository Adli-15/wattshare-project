package wattshare;

import java.time.LocalDate;
import wattshare.dao.UsageLogDao;

public class UsageCheck {
    public static void main(String[] args) throws Exception {
        var dao = new UsageLogDao();
        var from = LocalDate.of(2026, 11, 1);
        var to = LocalDate.of(2026, 11, 30);
        System.out.println(dao.search("", from, to).size());
        System.out.println(dao.totals(from, to));
    }
}