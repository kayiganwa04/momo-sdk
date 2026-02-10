package com.ys.sdk;

/**
 * Holds pending ship info for MoMo redirect. When user returns from MoMo app
 * we look up by orderId and call ship() with this data.
 */
public class PendingMoMoOrder {

    public final int slot;
    public final int cupType;
    public final String shipJson;
    public final String tradeNo;

    public PendingMoMoOrder(int slot, int cupType, String shipJson, String tradeNo) {
        this.slot = slot;
        this.cupType = cupType;
        this.shipJson = shipJson;
        this.tradeNo = tradeNo;
    }
}
