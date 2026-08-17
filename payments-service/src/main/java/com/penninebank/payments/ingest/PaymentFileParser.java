package com.penninebank.payments.ingest;

import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import java.io.ByteArrayInputStream;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * Parser for the ISO 20022 pain.001 customer credit transfer initiation files
 * submitted by corporate customers through the bulk payments channel. Each
 * credit transfer transaction in the file is mapped to an internal instruction.
 */
public class PaymentFileParser {

    public List<CreditTransfer> parse(byte[] xml) {
        try {
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            factory.setNamespaceAware(true);
            DocumentBuilder builder = factory.newDocumentBuilder();
            Document document = builder.parse(new ByteArrayInputStream(xml));

            List<CreditTransfer> transfers = new ArrayList<>();
            NodeList txNodes = document.getElementsByTagName("CdtTrfTxInf");
            for (int i = 0; i < txNodes.getLength(); i++) {
                Node node = txNodes.item(i);
                if (node instanceof Element) {
                    transfers.add(toTransfer((Element) node));
                }
            }
            return transfers;
        } catch (Exception e) {
            throw new IllegalArgumentException("Unable to parse payment initiation file", e);
        }
    }

    private CreditTransfer toTransfer(Element tx) {
        CreditTransfer transfer = new CreditTransfer();
        transfer.setEndToEndId(text(tx, "EndToEndId"));
        transfer.setCreditorName(text(tx, "Nm"));
        transfer.setCreditorIban(text(tx, "IBAN"));
        String amount = text(tx, "InstdAmt");
        if (amount != null && !amount.isBlank()) {
            transfer.setAmount(new BigDecimal(amount));
        }
        transfer.setRemittanceInfo(text(tx, "Ustrd"));
        return transfer;
    }

    private String text(Element parent, String tag) {
        NodeList nodes = parent.getElementsByTagName(tag);
        if (nodes.getLength() == 0) {
            return null;
        }
        return nodes.item(0).getTextContent();
    }
}
