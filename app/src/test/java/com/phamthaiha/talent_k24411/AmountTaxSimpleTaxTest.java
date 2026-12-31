package com.phamthaiha.talent_k24411;

import org.junit.Test;

import static com.phamthaiha.talent_k24411.AmountTaxActivity.getAmountTaxSimple;
import static com.phamthaiha.talent_k24411.AmountTaxActivity.getAmountTaxFullTopping;
import static com.phamthaiha.talent_k24411.AmountTaxActivity.getEmployeeInsurance;
import static org.junit.Assert.assertEquals;

public class AmountTaxSimpleTaxTest {
    @Test
    public void monthlyTaxAtAndAboveEachLimit() {
        assertEquals(0, getAmountTaxSimple(0));
        assertEquals(500_000, getAmountTaxSimple(10_000_000));
        assertEquals(500_010, getAmountTaxSimple(10_000_100));
        assertEquals(2_500_000, getAmountTaxSimple(30_000_000));
        assertEquals(2_500_020, getAmountTaxSimple(30_000_100));
        assertEquals(8_500_000, getAmountTaxSimple(60_000_000));
        assertEquals(8_500_030, getAmountTaxSimple(60_000_100));
        assertEquals(14_500_000, getAmountTaxSimple(80_000_000));
        assertEquals(20_500_000, getAmountTaxSimple(100_000_000));
        assertEquals(20_500_035, getAmountTaxSimple(100_000_100));
    }

    @Test
    public void roundsToDongWithoutOverflow() {
        assertEquals(1, getAmountTaxSimple(10));
        assertEquals(14_537_037, getAmountTaxSimple(80_123_456));
        assertEquals(737_119_276, getAmountTaxSimple(Integer.MAX_VALUE));
    }

    @Test
    public void fullTaxAppliesPersonalAndDependentDeductions() {
        assertEquals(0, fullTax(15_500_000, 0));
        assertEquals(366_125, fullTax(25_500_000, 0));
        assertEquals(0, fullTax(27_900_000, 2));
        assertEquals(5_798_600, fullTax(80_000_000, 2));
        assertEquals(4_558_600, fullTax(80_000_000, 3));
        assertEquals(0, fullTax(80_000_000, Integer.MAX_VALUE));
    }

    private int fullTax(int salary, int dependents) {
        return getAmountTaxFullTopping(salary, dependents, getEmployeeInsurance(salary));
    }

    @Test
    public void insuranceUsesSeparateCapsForRegionOne() {
        assertEquals(0, getEmployeeInsurance(0));
        assertEquals(2_100_000, getEmployeeInsurance(20_000_000));
        assertEquals(5_313_000, getEmployeeInsurance(50_600_000));
        assertEquals(5_607_000, getEmployeeInsurance(80_000_000));
        assertEquals(5_869_000, getEmployeeInsurance(106_200_000));
        assertEquals(5_869_000, getEmployeeInsurance(Integer.MAX_VALUE));
    }
}
