package wattshare.model;

import java.math.BigDecimal;
import java.time.LocalDate;

public record BillPeriod(int id, LocalDate start, LocalDate end,
        BigDecimal actualKwh, BigDecimal totalAmount) 
{
    @Override
    public String toString() { return start + " to " + end; }
}