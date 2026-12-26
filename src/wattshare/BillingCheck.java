package wattshare;

import wattshare.service.BillingService;

public class BillingCheck {
    public static void main(String[] args) throws Exception {
        System.out.println(new BillingService().calculate(1));
    }
}