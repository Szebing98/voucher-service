package com.prizm.campaign;

import com.prizm.campaign.dto.RedeemResponse;
import com.prizm.campaign.service.VoucherService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import static org.junit.jupiter.api.Assertions.assertEquals;

@SpringBootTest
@Transactional
class VoucherServiceTest {

    @Autowired
    private VoucherService voucherService;

    @Test
    void redeemActiveVoucherSucceeds() {
        RedeemResponse res = voucherService.redeem("RAYA-0001", "user-1");
        assertEquals("OK", res.getResult());
    }

    @Test
    void redeemAlreadyRedeemedVoucherFails() {
        RedeemResponse res = voucherService.redeem("RAYA-0004", "user-2");
        assertEquals("FAILED", res.getResult());
    }

    @Test
    void redeemUnknownCodeFails() {
        RedeemResponse res = voucherService.redeem("NOPE-9999", "user-3");
        assertEquals("FAILED", res.getResult());
    }

    @Test
    void redeemAtPerUserLimitFailsWithClearReason() {
        RedeemResponse res = voucherService.redeem("RAYA-0001", "user-99");

        assertEquals("FAILED", res.getResult());
        assertEquals("User redemption limit reached", res.getMessage());
    }

    @Test
    void userCanRedeemUpToCampaignLimit() {
        assertEquals("OK", voucherService.redeem("RAYA-0001", "new-user").getResult());
        assertEquals("OK", voucherService.redeem("RAYA-0002", "new-user").getResult());

        RedeemResponse third = voucherService.redeem("RAYA-0003", "new-user");
        assertEquals("FAILED", third.getResult());
        assertEquals("User redemption limit reached", third.getMessage());
    }

    @Test
    void limitIsScopedToCampaign() {
        voucherService.redeem("RAYA-0001", "multi-campaign-user");
        voucherService.redeem("RAYA-0002", "multi-campaign-user");

        assertEquals("OK",
                voucherService.redeem("MRDK-0001", "multi-campaign-user").getResult());
    }
}
