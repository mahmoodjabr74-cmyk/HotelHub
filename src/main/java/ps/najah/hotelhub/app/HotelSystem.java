package ps.najah.hotelhub.app;

import ps.najah.hotelhub.command.CommandHistory;
import ps.najah.hotelhub.notification.MessageLog;
import ps.najah.hotelhub.payment.PaymentGatewayRegistry;
import ps.najah.hotelhub.pricing.ActivePricingPolicy;
import ps.najah.hotelhub.service.AuditLog;
import ps.najah.hotelhub.service.BookingService;
import ps.najah.hotelhub.service.CancellationService;
import ps.najah.hotelhub.service.GuestService;
import ps.najah.hotelhub.service.HousekeepingService;
import ps.najah.hotelhub.service.PaymentService;
import ps.najah.hotelhub.service.ReportService;
import ps.najah.hotelhub.service.RoomService;
import ps.najah.hotelhub.service.StayService;

/** The fully wired application (built by Main) handed to the user interface. */
public record HotelSystem(
        GuestService guests,
        RoomService rooms,
        BookingService bookings,
        PaymentService payments,
        StayService stays,
        CancellationService cancellations,
        HousekeepingService housekeeping,
        ReportService reports,
        ActivePricingPolicy pricing,
        PaymentGatewayRegistry paymentProviders,
        CommandHistory history,
        AuditLog auditLog,
        MessageLog sentEmails,
        MessageLog sentSms,
        AdjustableClock clock) {
}
