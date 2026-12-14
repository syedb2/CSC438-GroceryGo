package com.example.grocerygo

import com.example.grocerygo.scan.PriceTag
import com.example.grocerygo.scan.parsePriceTag
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class PriceTagTest {
    @Test fun parsesProductAndMarkedPrice() {
        assertEquals(PriceTag("ROLLED OATS", "4.79"), parsePriceTag("SALE\nROLLED OATS\n\$ 4.79"))
    }

    @Test fun prefersMarkedPriceOverOtherNumbers() {
        assertEquals(PriceTag("WHOLE MILK", "3.25"), parsePriceTag("WHOLE MILK \$3.25\n12.88"))
    }

    @Test fun acceptsAnIsolatedPlainPrice() {
        assertEquals(PriceTag("BREAD", "2.50"), parsePriceTag("BREAD\n2.50 each\nSKU 724"))
    }

    @Test fun leavesAmbiguousAndBulkPricesBlankForReview() {
        assertNull(parsePriceTag("BREAD\nWAS \$3.50\nNOW \$2.50").price)
        assertNull(parsePriceTag("BREAD\n2 FOR \$5.00").price)
        assertNull(parsePriceTag("APPLES\n\$1.99 / lb").price)
        assertNull(parsePriceTag("BREAD\n\$2.505").price)
    }

    @Test fun emptyTextDoesNotMakeUpValues() {
        assertEquals(PriceTag(null, null), parsePriceTag(" \n"))
    }
}
