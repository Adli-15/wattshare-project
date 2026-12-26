package wattshare;

import wattshare.dao.ApplianceDao;

public class ApplianceCheck {
    public static void main(String[] args) throws Exception {
        System.out.println(new ApplianceDao().search(""));
        System.out.println(new ApplianceDao().search("f"));
    }
}