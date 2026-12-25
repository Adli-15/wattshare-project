package wattshare;

import wattshare.dao.ResidentDao;

public class ResidentCheck {
    public static void main(String[] args) throws Exception {
        System.out.println(new ResidentDao().search(""));
        System.out.println(new ResidentDao().search("ah"));
    }
}