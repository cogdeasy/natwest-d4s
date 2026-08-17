package com.penninebank.payments;

import com.penninebank.payments.ingest.CreditTransfer;
import com.penninebank.payments.ingest.PaymentFileParser;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class PaymentFileParserTest {

    private static final String PAIN_001 = "<?xml version=\"1.0\" encoding=\"UTF-8\"?>"
            + "<Document><CstmrCdtTrfInitn><PmtInf>"
            + "<CdtTrfTxInf>"
            + "<PmtId><EndToEndId>E2E-0001</EndToEndId></PmtId>"
            + "<Amt><InstdAmt Ccy=\"GBP\">1250.00</InstdAmt></Amt>"
            + "<Cdtr><Nm>Ridgeway Supplies Ltd</Nm></Cdtr>"
            + "<CdtrAcct><Id><IBAN>GB29PENN60161331926819</IBAN></Id></CdtrAcct>"
            + "<RmtInf><Ustrd>INVOICE 8891</Ustrd></RmtInf>"
            + "</CdtTrfTxInf>"
            + "<CdtTrfTxInf>"
            + "<PmtId><EndToEndId>E2E-0002</EndToEndId></PmtId>"
            + "<Amt><InstdAmt Ccy=\"GBP\">75.50</InstdAmt></Amt>"
            + "<Cdtr><Nm>Calder Facilities</Nm></Cdtr>"
            + "<CdtrAcct><Id><IBAN>GB29PENN60161344556677</IBAN></Id></CdtrAcct>"
            + "<RmtInf><Ustrd>CLEANING JUL</Ustrd></RmtInf>"
            + "</CdtTrfTxInf>"
            + "</PmtInf></CstmrCdtTrfInitn></Document>";

    @Test
    void parsesEveryCreditTransferInTheFile() {
        List<CreditTransfer> transfers =
                new PaymentFileParser().parse(PAIN_001.getBytes(StandardCharsets.UTF_8));

        assertEquals(2, transfers.size());
        assertEquals("E2E-0001", transfers.get(0).getEndToEndId());
        assertEquals(new BigDecimal("1250.00"), transfers.get(0).getAmount());
        assertEquals("Ridgeway Supplies Ltd", transfers.get(0).getCreditorName());
        assertEquals("GB29PENN60161344556677", transfers.get(1).getCreditorIban());
        assertEquals("CLEANING JUL", transfers.get(1).getRemittanceInfo());
    }
}
