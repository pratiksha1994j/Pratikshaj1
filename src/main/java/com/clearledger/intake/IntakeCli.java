package com.clearledger.intake;

import java.time.Clock;

/**
 * Try an intake against the running bank simulator.
 * <pre>
 *   ./lab run IntakeCli CUST-1001 TXN-5001 DUPL 2499
 *   ./lab run IntakeCli CUST-1001 TXN-5001 DUPL 2499 -Dintake.impl=new
 * </pre>
 */
public final class IntakeCli {

    public static void main(String[] args) {
        if (args.length < 4) {
            System.out.println("Usage: ./lab run IntakeCli <customer_id> <txn_id> <category> <amount> [-Dintake.impl=new]");
            System.exit(2);
        }
        IntakeRequest req = IntakeRequest.of(args[0], args[1], args[2], Double.parseDouble(args[3]));
        IntakeValidator intake = Intakes.fromSystemProperty(new LiveBank(), Clock.system(Drp2026.BANK_ZONE));
        IntakeResult result = intake.validate(req);
        System.out.println("intake      : " + Intakes.selected());
        System.out.println("request     : " + req);
        System.out.println("accepted    : " + result.accepted());
        System.out.println("rejections  : " + result.rejections());
        System.out.println("out of time : " + result.outOfTime());
        System.out.println("route       : " + result.route());
        System.out.println("prov. credit: " + result.provisionalCredit());
    }
}
